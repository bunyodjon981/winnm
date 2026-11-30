#ifndef WALLPAPER_ENGINE_H
#define WALLPAPER_ENGINE_H

#include <windows.h>
#include <gdiplus.h>
#include <string>
#include <vector>

enum WallpaperCategory {
    CAT_LIVE = 0,
    CAT_STATIC = 1,
    CAT_ANIMATED = 2
};

enum AtmosphereType {
    ATM_SNOW = 0,
    ATM_RAIN = 1,
    ATM_LEAVES = 2,
    ATM_PETALS = 3,
    ATM_STARS = 4,
    ATM_MIST = 5
};

enum ClickEffectType {
    EFF_RIPPLE = 0,
    EFF_SUNLIGHT = 1,
    EFF_DROPLETS = 2,
    EFF_LEAVES = 3,
    EFF_STARS = 4
};

struct WallpaperEntry {
    int id;
    std::wstring title;
    std::wstring subtitle;
    WallpaperCategory category;
    AtmosphereType atmos;
    bool isSnowy;
    unsigned int seed;
};

struct AmbientParticle {
    float x;
    float y;
    float radius;
    float speedY;
    float speedX;
    float phase;
    BYTE alpha;
};

struct BurstParticle {
    float x;
    float y;
    float vx;
    float vy;
    float size;
    float life;
    float maxLife;
    COLORREF color;
    int shapeType;
    float angle;
};

struct RingWave {
    float x;
    float y;
    float radius;
    float maxRadius;
    float life;
    float maxLife;
    COLORREF color;
};

class WallpaperEngine {
public:
    WallpaperEngine();
    ~WallpaperEngine();

    const std::vector<WallpaperEntry>& GetAll() const { return m_catalog; }
    const WallpaperEntry& FindById(int id) const;

    void SpawnClickBurst(float x, float y, ClickEffectType effect);
    void StepParticles(float dt, int width, int height, AtmosphereType atmos);

    void RenderScene(Gdiplus::Graphics& g, int width, int height, const WallpaperEntry& item,
                     float timeSec, float mouseXNorm, float mouseYNorm, bool animateOverlay);
    void RenderClickBursts(Gdiplus::Graphics& g);
    void RenderAtmosphereOverlay(Gdiplus::Graphics& g, int width, int height, AtmosphereType atmos, float timeSec);

    bool SaveStaticWallpaperBmp(const WallpaperEntry& item, int width, int height, const std::wstring& path);

private:
    std::vector<WallpaperEntry> m_catalog;
    std::vector<AmbientParticle> m_ambient;
    std::vector<BurstParticle> m_particles;
    std::vector<RingWave> m_rings;
    unsigned int m_rngState;

    int m_cachedId;
    Gdiplus::Bitmap* m_cachedPhoto;

    void LoadCatalogFromResources();
    Gdiplus::Bitmap* GetPhotoBitmap(int id);
    float NextRand01();
    static Gdiplus::Color ToGpColor(COLORREF c, BYTE alpha = 255);
};

#endif
