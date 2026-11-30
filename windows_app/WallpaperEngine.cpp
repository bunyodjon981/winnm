#include "WallpaperEngine.h"
#include <objidl.h>
#include <cmath>
#include <cstdio>
#include <cstdlib>
#include <sstream>

using namespace Gdiplus;

static float QuickRand(unsigned int& state) {
    state = state * 1664525u + 1013904223u;
    return (float)((state >> 8) & 0xFFFF) / 65535.0f;
}

static int ClampInt(int v, int lo, int hi) {
    if (v < lo) return lo;
    if (v > hi) return hi;
    return v;
}

static std::wstring Utf8ToWide(const std::string& str) {
    if (str.empty()) return L"";
    int needed = MultiByteToWideChar(CP_UTF8, 0, str.c_str(), (int)str.size(), NULL, 0);
    if (needed <= 0) return L"";
    std::wstring out(needed, 0);
    MultiByteToWideChar(CP_UTF8, 0, str.c_str(), (int)str.size(), &out[0], needed);
    return out;
}

WallpaperEngine::WallpaperEngine() : m_rngState(20261130u), m_cachedId(-1), m_cachedPhoto(NULL) {
    LoadCatalogFromResources();

    m_ambient.resize(85);
    int scrW = GetSystemMetrics(SM_CXSCREEN);
    int scrH = GetSystemMetrics(SM_CYSCREEN);
    if (scrW < 640) scrW = 1280;
    if (scrH < 480) scrH = 720;

    for (size_t i = 0; i < m_ambient.size(); ++i) {
        m_ambient[i].x = NextRand01() * scrW;
        m_ambient[i].y = NextRand01() * scrH;
        m_ambient[i].radius = 1.6f + NextRand01() * 2.8f;
        m_ambient[i].speedY = 140.0f + NextRand01() * 140.0f;
        m_ambient[i].speedX = (NextRand01() - 0.5f) * 28.0f;
        m_ambient[i].phase = NextRand01() * 6.28318f;
        m_ambient[i].alpha = (BYTE)(140 + (int)(NextRand01() * 90.0f));
    }
}

WallpaperEngine::~WallpaperEngine() {
    if (m_cachedPhoto) {
        delete m_cachedPhoto;
        m_cachedPhoto = NULL;
    }
}

float WallpaperEngine::NextRand01() {
    return QuickRand(m_rngState);
}

Color WallpaperEngine::ToGpColor(COLORREF c, BYTE alpha) {
    return Color(alpha, GetRValue(c), GetGValue(c), GetBValue(c));
}

void WallpaperEngine::LoadCatalogFromResources() {
    m_catalog.clear();
    HRSRC hRes = FindResourceW(NULL, MAKEINTRESOURCEW(999), RT_RCDATA);
    if (hRes) {
        HGLOBAL hMem = LoadResource(NULL, hRes);
        DWORD sz = SizeofResource(NULL, hRes);
        const char* data = hMem ? (const char*)LockResource(hMem) : NULL;
        if (data && sz > 0) {
            std::string raw(data, sz);
            std::istringstream iss(raw);
            std::string line;
            while (std::getline(iss, line)) {
                if (!line.empty() && line[line.size() - 1] == '\r') line.erase(line.size() - 1);
                if (line.empty()) continue;

                size_t p1 = line.find('|');
                size_t p2 = (p1 != std::string::npos) ? line.find('|', p1 + 1) : std::string::npos;
                size_t p3 = (p2 != std::string::npos) ? line.find('|', p2 + 1) : std::string::npos;
                if (p1 == std::string::npos || p2 == std::string::npos || p3 == std::string::npos) continue;

                int id = atoi(line.substr(0, p1).c_str());
                int cat = atoi(line.substr(p1 + 1, p2 - p1 - 1).c_str());
                int atm = atoi(line.substr(p2 + 1, p3 - p2 - 1).c_str());
                std::wstring title = Utf8ToWide(line.substr(p3 + 1));

                WallpaperEntry e;
                e.id = id;
                e.title = title;
                if (cat == 0) e.subtitle = L"Jonli Fon (Haqiqiy manzara + animatsiya)";
                else if (cat == 1) e.subtitle = L"Statik Fon Rasm (Haqiqiy HD manzara)";
                else e.subtitle = L"Animatsiyali Fon (Haqiqiy manzara + effekt)";
                e.category = (WallpaperCategory)ClampInt(cat, 0, 2);
                e.atmos = (AtmosphereType)ClampInt(atm, 0, 5);
                e.isSnowy = (e.atmos == ATM_SNOW);
                e.seed = (unsigned int)(1000 + id * 37);
                m_catalog.push_back(e);
            }
        }
    }

    if (m_catalog.empty()) {
        for (int i = 1; i <= 300; ++i) {
            WallpaperEntry e;
            e.id = i;
            wchar_t buf[96];
            swprintf(buf, 96, L"Tabiat Manzarasi #%d", i);
            e.title = buf;
            e.subtitle = L"Haqiqiy manzara";
            e.category = (i <= 100) ? CAT_LIVE : ((i <= 200) ? CAT_STATIC : CAT_ANIMATED);
            e.atmos = ATM_MIST;
            e.isSnowy = false;
            e.seed = (unsigned int)(1000 + i * 37);
            m_catalog.push_back(e);
        }
    }
}

Bitmap* WallpaperEngine::GetPhotoBitmap(int id) {
    if (m_cachedId == id && m_cachedPhoto != NULL) {
        return m_cachedPhoto;
    }
    if (m_cachedPhoto) {
        delete m_cachedPhoto;
        m_cachedPhoto = NULL;
    }
    m_cachedId = id;

    HRSRC hRes = FindResourceW(NULL, MAKEINTRESOURCEW(1000 + id), RT_RCDATA);
    if (!hRes) return NULL;
    HGLOBAL hResData = LoadResource(NULL, hRes);
    DWORD sz = SizeofResource(NULL, hRes);
    const void* pBytes = hResData ? LockResource(hResData) : NULL;
    if (!pBytes || sz == 0) return NULL;

    HGLOBAL hMem = GlobalAlloc(GMEM_MOVEABLE, sz);
    if (!hMem) return NULL;
    void* dst = GlobalLock(hMem);
    if (dst) {
        CopyMemory(dst, pBytes, sz);
        GlobalUnlock(hMem);
    }

    IStream* pStream = NULL;
    if (SUCCEEDED(CreateStreamOnHGlobal(hMem, TRUE, &pStream)) && pStream) {
        Bitmap* loaded = Bitmap::FromStream(pStream, FALSE);
        pStream->Release();
        if (loaded && loaded->GetLastStatus() == Ok) {
            m_cachedPhoto = loaded;
        } else {
            if (loaded) delete loaded;
        }
    } else {
        GlobalFree(hMem);
    }
    return m_cachedPhoto;
}

const WallpaperEntry& WallpaperEngine::FindById(int id) const {
    for (size_t i = 0; i < m_catalog.size(); ++i) {
        if (m_catalog[i].id == id) return m_catalog[i];
    }
    return m_catalog[0];
}

void WallpaperEngine::SpawnClickBurst(float x, float y, ClickEffectType effect) {
    COLORREF ringCol = RGB(255, 255, 255);
    if (effect == EFF_SUNLIGHT) ringCol = RGB(255, 240, 190);
    else if (effect == EFF_DROPLETS) ringCol = RGB(195, 235, 255);
    else if (effect == EFF_LEAVES) ringCol = RGB(245, 200, 130);

    RingWave rw;
    rw.x = x;
    rw.y = y;
    rw.radius = 6.0f;
    rw.maxRadius = 90.0f;
    rw.life = 0.0f;
    rw.maxLife = 0.65f;
    rw.color = ringCol;
    m_rings.push_back(rw);

    int count = 14;
    int shape = 0;
    if (effect == EFF_RIPPLE) count = 5;
    else if (effect == EFF_LEAVES) { shape = 1; count = 14; }
    else if (effect == EFF_STARS) { shape = 2; count = 14; }

    for (int i = 0; i < count; ++i) {
        float ang = (6.28318f * i / count) + (NextRand01() - 0.5f) * 0.5f;
        float spd = 80.0f + NextRand01() * 170.0f;
        BurstParticle bp;
        bp.x = x;
        bp.y = y;
        bp.vx = cosf(ang) * spd;
        bp.vy = sinf(ang) * spd;
        bp.size = 2.6f + NextRand01() * 3.6f;
        bp.life = 0.0f;
        bp.maxLife = 0.5f + NextRand01() * 0.4f;
        bp.color = (i % 2 == 0) ? RGB(255, 255, 255) : ringCol;
        bp.shapeType = shape;
        bp.angle = NextRand01() * 360.0f;
        m_particles.push_back(bp);
    }

    if (m_particles.size() > 200) {
        m_particles.erase(m_particles.begin(), m_particles.begin() + (m_particles.size() - 200));
    }
    if (m_rings.size() > 18) {
        m_rings.erase(m_rings.begin(), m_rings.begin() + (m_rings.size() - 18));
    }
}

void WallpaperEngine::StepParticles(float dt, int width, int height, AtmosphereType atmos) {
    if (dt < 0.001f) dt = 0.001f;
    if (dt > 0.05f) dt = 0.05f;
    if (width < 100) width = 1280;
    if (height < 100) height = 720;

    float mult = (atmos == ATM_RAIN) ? 2.4f : ((atmos == ATM_MIST) ? 0.45f : 1.0f);

    for (size_t i = 0; i < m_ambient.size(); ++i) {
        AmbientParticle& p = m_ambient[i];
        p.y += p.speedY * mult * dt;
        p.phase += dt * 2.0f;
        if (atmos == ATM_RAIN) {
            p.x -= 45.0f * dt;
        } else {
            p.x += (sinf(p.phase) * 26.0f + p.speedX) * dt;
        }

        if (p.y > height + 10.0f) {
            p.y = -10.0f;
            p.x = NextRand01() * width;
        }
        if (p.x < -10.0f) p.x = (float)width + 10.0f;
        if (p.x > width + 10.0f) p.x = -10.0f;
    }

    for (size_t i = 0; i < m_rings.size(); ) {
        RingWave& r = m_rings[i];
        r.life += dt;
        if (r.life >= r.maxLife) {
            m_rings.erase(m_rings.begin() + i);
            continue;
        }
        float t = r.life / r.maxLife;
        r.radius = r.maxRadius * (1.0f - (1.0f - t) * (1.0f - t));
        ++i;
    }

    for (size_t i = 0; i < m_particles.size(); ) {
        BurstParticle& p = m_particles[i];
        p.life += dt;
        if (p.life >= p.maxLife) {
            m_particles.erase(m_particles.begin() + i);
            continue;
        }
        p.x += p.vx * dt;
        p.y += p.vy * dt;
        p.vx *= 0.95f;
        p.vy *= 0.95f;
        p.vy += 80.0f * dt;
        p.angle += 110.0f * dt;
        ++i;
    }
}

void WallpaperEngine::RenderScene(Graphics& g, int width, int height, const WallpaperEntry& item,
                                  float timeSec, float mouseXNorm, float mouseYNorm, bool animateOverlay) {
    if (width <= 1 || height <= 1) return;
    g.SetInterpolationMode(InterpolationModeHighQualityBicubic);
    g.SetSmoothingMode(SmoothingModeAntiAlias);

    Bitmap* photo = GetPhotoBitmap(item.id);
    if (photo && photo->GetWidth() > 0 && photo->GetHeight() > 0) {
        float imgW = (float)photo->GetWidth();
        float imgH = (float)photo->GetHeight();
        float scaleX = (float)width / imgW;
        float scaleY = (float)height / imgH;
        float scale = (scaleX > scaleY) ? scaleX : scaleY;

        float extraScale = (item.category == CAT_LIVE && animateOverlay) ? 1.03f : 1.0f;
        float drawW = imgW * scale * extraScale;
        float drawH = imgH * scale * extraScale;
        float offsetX = ((float)width - drawW) * 0.5f;
        float offsetY = ((float)height - drawH) * 0.5f;
        if (item.category == CAT_LIVE && animateOverlay) {
            offsetX += (0.5f - mouseXNorm) * (drawW - width) * 0.6f;
            offsetY += (0.5f - mouseYNorm) * (drawH - height) * 0.6f;
        }
        g.DrawImage(photo, offsetX, offsetY, drawW, drawH);
    } else {
        LinearGradientBrush fallback(PointF(0, 0), PointF(0, (REAL)height),
                                     Color(255, 18, 32, 48), Color(255, 40, 62, 85));
        g.FillRectangle(&fallback, 0, 0, width, height);
    }

    if (animateOverlay && item.category != CAT_STATIC) {
        RenderAtmosphereOverlay(g, width, height, item.atmos, timeSec);
    }
}

void WallpaperEngine::RenderAtmosphereOverlay(Graphics& g, int width, int height, AtmosphereType atmos, float timeSec) {
    if (atmos == ATM_SNOW) {
        // Subtle natural flakes rendered strictly behind desktop icons (inside wallpaper only)
        for (size_t i = 0; i < m_ambient.size(); ++i) {
            const AmbientParticle& f = m_ambient[i];
            float px = fmodf(f.x, (float)width);
            float py = fmodf(f.y, (float)height);
            SolidBrush sb(Color(f.alpha, 255, 255, 255));
            g.FillEllipse(&sb, px, py, f.radius * 1.4f, f.radius * 1.4f);
        }
    } else if (atmos == ATM_RAIN) {
        Pen rp(Color(115, 215, 235, 255), 1.4f);
        for (size_t i = 0; i < m_ambient.size(); ++i) {
            const AmbientParticle& f = m_ambient[i];
            float px = fmodf(f.x, (float)width);
            float py = fmodf(f.y, (float)height);
            g.DrawLine(&rp, px, py, px - 5.0f, py + 16.0f);
        }
    } else if (atmos == ATM_LEAVES) {
        for (size_t i = 0; i < m_ambient.size(); i += 2) {
            const AmbientParticle& f = m_ambient[i];
            float px = fmodf(f.x, (float)width);
            float py = fmodf(f.y, (float)height);
            SolidBrush lb((i % 4 == 0) ? Color(185, 228, 130, 42) : Color(185, 204, 82, 32));
            g.FillEllipse(&lb, px, py, f.radius * 2.4f, f.radius * 1.3f);
        }
    } else if (atmos == ATM_PETALS) {
        for (size_t i = 0; i < m_ambient.size(); i += 2) {
            const AmbientParticle& f = m_ambient[i];
            float px = fmodf(f.x, (float)width);
            float py = fmodf(f.y, (float)height);
            SolidBrush pb(Color(195, 255, 212, 226));
            g.FillEllipse(&pb, px, py, f.radius * 2.1f, f.radius * 1.2f);
        }
    } else if (atmos == ATM_STARS) {
        for (size_t i = 0; i < 36; ++i) {
            const AmbientParticle& f = m_ambient[i];
            float px = fmodf(f.x, (float)width);
            float py = fmodf(f.y * 0.65f, (float)height * 0.65f);
            int a = ClampInt((int)(90.0f + 130.0f * fabsf(sinf(timeSec * 1.8f + (float)i))), 30, 225);
            SolidBrush sb(Color((BYTE)a, 255, 252, 235));
            g.FillEllipse(&sb, px, py, 2.3f, 2.3f);
        }
    } else {
        for (size_t i = 0; i < 24; ++i) {
            const AmbientParticle& f = m_ambient[i];
            float px = fmodf(f.x + timeSec * 12.0f, (float)width);
            float py = fmodf(f.y, (float)height);
            SolidBrush mb(Color(38, 255, 255, 255));
            g.FillEllipse(&mb, px, py, f.radius * 3.2f, f.radius * 3.2f);
        }
    }
}

void WallpaperEngine::RenderClickBursts(Graphics& g) {
    for (size_t i = 0; i < m_rings.size(); ++i) {
        const RingWave& r = m_rings[i];
        int alpha = ClampInt((int)((1.0f - r.life / r.maxLife) * 200.0f), 0, 255);
        Pen p(ToGpColor(r.color, (BYTE)alpha), 2.0f);
        g.DrawEllipse(&p, r.x - r.radius, r.y - r.radius, r.radius * 2.0f, r.radius * 2.0f);
    }

    for (size_t i = 0; i < m_particles.size(); ++i) {
        const BurstParticle& pt = m_particles[i];
        int alpha = ClampInt((int)((1.0f - pt.life / pt.maxLife) * 235.0f), 0, 255);
        SolidBrush sb(ToGpColor(pt.color, (BYTE)alpha));
        if (pt.shapeType == 1) {
            g.FillEllipse(&sb, pt.x - pt.size * 1.4f, pt.y - pt.size * 0.7f, pt.size * 2.8f, pt.size * 1.4f);
        } else {
            g.FillEllipse(&sb, pt.x - pt.size, pt.y - pt.size, pt.size * 2.0f, pt.size * 2.0f);
        }
    }
}

bool WallpaperEngine::SaveStaticWallpaperBmp(const WallpaperEntry& item, int width, int height, const std::wstring& path) {
    if (width < 640) width = 1280;
    if (height < 480) height = 720;

    HDC screenDc = GetDC(NULL);
    HDC memDc = CreateCompatibleDC(screenDc);
    BITMAPINFO bmi;
    ZeroMemory(&bmi, sizeof(bmi));
    bmi.bmiHeader.biSize = sizeof(BITMAPINFOHEADER);
    bmi.bmiHeader.biWidth = width;
    bmi.bmiHeader.biHeight = height;
    bmi.bmiHeader.biPlanes = 1;
    bmi.bmiHeader.biBitCount = 24;
    bmi.bmiHeader.biCompression = BI_RGB;

    void* pBits = NULL;
    HBITMAP hBmp = CreateDIBSection(memDc, &bmi, DIB_RGB_COLORS, &pBits, NULL, 0);
    if (!hBmp || !pBits) {
        DeleteDC(memDc);
        ReleaseDC(NULL, screenDc);
        return false;
    }

    HGDIOBJ old = SelectObject(memDc, hBmp);
    {
        Graphics g(memDc);
        RenderScene(g, width, height, item, 0.0f, 0.5f, 0.5f, false);
    }
    SelectObject(memDc, old);

    int rowBytes = ((width * 3 + 3) / 4) * 4;
    DWORD dataSize = (DWORD)(rowBytes * height);

    BITMAPFILEHEADER bfh;
    ZeroMemory(&bfh, sizeof(bfh));
    bfh.bfType = 0x4D42;
    bfh.bfOffBits = sizeof(BITMAPFILEHEADER) + sizeof(BITMAPINFOHEADER);
    bfh.bfSize = bfh.bfOffBits + dataSize;

    HANDLE hf = CreateFileW(path.c_str(), GENERIC_WRITE, 0, NULL, CREATE_ALWAYS, FILE_ATTRIBUTE_NORMAL, NULL);
    bool ok = false;
    if (hf != INVALID_HANDLE_VALUE) {
        DWORD written = 0;
        WriteFile(hf, &bfh, sizeof(bfh), &written, NULL);
        WriteFile(hf, &bmi.bmiHeader, sizeof(BITMAPINFOHEADER), &written, NULL);
        WriteFile(hf, pBits, dataSize, &written, NULL);
        CloseHandle(hf);
        ok = true;
    }

    DeleteObject(hBmp);
    DeleteDC(memDc);
    ReleaseDC(NULL, screenDc);
    return ok;
}
