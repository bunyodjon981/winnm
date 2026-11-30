#include <windows.h>
#include <commctrl.h>
#include <shlobj.h>
#include <gdiplus.h>
#include <vector>
#include <string>
#include <cstdio>
#include <cwchar>

#include "WallpaperEngine.h"

using namespace Gdiplus;

#define WM_TRAYICON       (WM_USER + 100)
#define WM_DESKTOP_CLICK  (WM_USER + 101)

#define IDC_SEARCH_EDIT   1001
#define IDC_CAT_COMBO     1002
#define IDC_EFF_COMBO     1003
#define IDC_WALL_LIST     1005
#define IDC_BTN_LIVE      1006
#define IDC_BTN_STATIC    1007
#define IDC_STARTUP_CHK   1013
#define IDC_PREVIEW_BOX   1014
#define IDC_BTN_RESTORE   1016
#define IDC_BTN_UNINSTALL 1017

#define ID_TRAY_OPEN      2001
#define ID_TRAY_EXIT      2002

static WallpaperEngine* g_engine = NULL;

static HWND g_hMain = NULL;
static HWND g_hLive = NULL;
static HWND g_hPreview = NULL;
static HWND g_hSearch = NULL;
static HWND g_hCatCombo = NULL;
static HWND g_hEffCombo = NULL;
static HWND g_hWallList = NULL;
static HWND g_hStartupChk = NULL;
static HWND g_hStatusLabel = NULL;

static HHOOK g_mouseHook = NULL;
static HFONT g_uiFont = NULL;
static HFONT g_boldFont = NULL;
static HBRUSH g_bgBrush = NULL;
static HBRUSH g_panelBrush = NULL;

static std::vector<int> g_filteredIds;
static int g_selectedId = 1;
static ClickEffectType g_clickEffect = EFF_RIPPLE;
static float g_timeSec = 0.0f;
static float g_mouseXNorm = 0.5f;
static float g_mouseYNorm = 0.45f;
static NOTIFYICONDATAW g_nid;

// ---------------------------------------------------------------------------
// Backup & Full Restore / Self-Uninstall Helpers
// ---------------------------------------------------------------------------
static std::wstring GetAppDataFolder() {
    wchar_t base[MAX_PATH] = {0};
    if (SUCCEEDED(SHGetFolderPathW(NULL, CSIDL_LOCAL_APPDATA, NULL, 0, base))) {
        std::wstring dir = std::wstring(base) + L"\\JonliFon";
        CreateDirectoryW(dir.c_str(), NULL);
        return dir;
    }
    return L".";
}

static void SaveInitialDesktopBackupIfNeeded() {
    std::wstring ini = GetAppDataFolder() + L"\\desktop_backup.ini";
    wchar_t already[16] = {0};
    GetPrivateProfileStringW(L"Desktop", L"Saved", L"", already, 16, ini.c_str());
    if (already[0] == L'1') return;

    wchar_t curWall[MAX_PATH] = {0};
    SystemParametersInfoW(SPI_GETDESKWALLPAPER, MAX_PATH, curWall, 0);
    if (wcsstr(curWall, L"JonliFon\\win7_wallpaper.bmp") != NULL) return;

    wchar_t style[32] = L"10";
    wchar_t tile[32] = L"0";
    HKEY hKey = NULL;
    if (RegOpenKeyExW(HKEY_CURRENT_USER, L"Control Panel\\Desktop", 0, KEY_QUERY_VALUE, &hKey) == ERROR_SUCCESS) {
        DWORD sz = sizeof(style);
        RegQueryValueExW(hKey, L"WallpaperStyle", NULL, NULL, (BYTE*)style, &sz);
        sz = sizeof(tile);
        RegQueryValueExW(hKey, L"TileWallpaper", NULL, NULL, (BYTE*)tile, &sz);
        RegCloseKey(hKey);
    }

    WritePrivateProfileStringW(L"Desktop", L"Wallpaper", curWall, ini.c_str());
    WritePrivateProfileStringW(L"Desktop", L"Style", style, ini.c_str());
    WritePrivateProfileStringW(L"Desktop", L"Tile", tile, ini.c_str());
    WritePrivateProfileStringW(L"Desktop", L"Saved", L"1", ini.c_str());
}

static void SaveActiveSelectionSettings() {
    std::wstring ini = GetAppDataFolder() + L"\\settings.ini";
    wchar_t idBuf[32];
    swprintf(idBuf, 32, L"%d", g_selectedId);
    WritePrivateProfileStringW(L"State", L"WallpaperId", idBuf, ini.c_str());
    wchar_t effBuf[32];
    swprintf(effBuf, 32, L"%d", (int)g_clickEffect);
    WritePrivateProfileStringW(L"State", L"ClickEffect", effBuf, ini.c_str());
}

static void LoadActiveSelectionSettings() {
    std::wstring ini = GetAppDataFolder() + L"\\settings.ini";
    int savedId = GetPrivateProfileIntW(L"State", L"WallpaperId", 1, ini.c_str());
    if (savedId >= 1 && savedId <= 300) g_selectedId = savedId;
    int savedEff = GetPrivateProfileIntW(L"State", L"ClickEffect", 0, ini.c_str());
    if (savedEff >= 0 && savedEff <= 4) g_clickEffect = (ClickEffectType)savedEff;
}

static void ToggleWindowsStartup(bool enable) {
    HKEY hKey = NULL;
    if (RegOpenKeyExW(HKEY_CURRENT_USER, L"Software\\Microsoft\\Windows\\CurrentVersion\\Run", 0, KEY_SET_VALUE, &hKey) == ERROR_SUCCESS) {
        if (enable) {
            wchar_t exePath[MAX_PATH] = {0};
            GetModuleFileNameW(NULL, exePath, MAX_PATH);
            std::wstring cmd = std::wstring(L"\"") + exePath + L"\" --live";
            RegSetValueExW(hKey, L"JonliFonWin7", 0, REG_SZ, (const BYTE*)cmd.c_str(), (DWORD)((cmd.size() + 1) * sizeof(wchar_t)));
        } else {
            RegDeleteValueW(hKey, L"JonliFonWin7");
        }
        RegCloseKey(hKey);
    }
}

struct EnumWorkerData {
    HWND workerW;
    HWND shellView;
};

static BOOL CALLBACK EnumWindowsFindWorker(HWND hwnd, LPARAM lParam) {
    HWND shellView = FindWindowExW(hwnd, NULL, L"SHELLDLL_DefView", NULL);
    if (shellView != NULL) {
        EnumWorkerData* data = (EnumWorkerData*)lParam;
        data->shellView = shellView;
        data->workerW = FindWindowExW(NULL, hwnd, L"WorkerW", NULL);
        return FALSE;
    }
    return TRUE;
}

static HWND GetDesktopWorkerW(bool createIfMissing) {
    HWND progman = FindWindowW(L"Progman", NULL);
    if (!progman) return NULL;
    if (createIfMissing) {
        DWORD_PTR res = 0;
        SendMessageTimeoutW(progman, 0x052C, 0, 0, SMTO_NORMAL, 1000, &res);
    }

    EnumWorkerData data;
    data.workerW = NULL;
    data.shellView = NULL;
    EnumWindows(EnumWindowsFindWorker, (LPARAM)&data);
    if (data.workerW == NULL && createIfMissing) {
        data.workerW = progman;
    }
    return data.workerW;
}

static void DetachLiveWallpaperFromDesktop() {
    if (g_hLive) {
        ShowWindow(g_hLive, SW_HIDE);
        SetParent(g_hLive, NULL);
    }
    HWND progman = FindWindowW(L"Progman", NULL);
    if (progman) {
        RedrawWindow(progman, NULL, NULL, RDW_INVALIDATE | RDW_ERASE | RDW_ALLCHILDREN | RDW_UPDATENOW);
    }
    EnumWorkerData data;
    data.workerW = NULL;
    data.shellView = NULL;
    EnumWindows(EnumWindowsFindWorker, (LPARAM)&data);
    if (data.workerW) {
        RedrawWindow(data.workerW, NULL, NULL, RDW_INVALIDATE | RDW_ERASE | RDW_ALLCHILDREN | RDW_UPDATENOW);
    }
    if (data.shellView) {
        RedrawWindow(data.shellView, NULL, NULL, RDW_INVALIDATE | RDW_ERASE | RDW_ALLCHILDREN | RDW_UPDATENOW);
    }
    InvalidateRect(NULL, NULL, TRUE);
}

static void RestoreOriginalDesktopState() {
    DetachLiveWallpaperFromDesktop();
    if (g_hStartupChk) SendMessageW(g_hStartupChk, BM_SETCHECK, BST_UNCHECKED, 0);
    ToggleWindowsStartup(false);

    std::wstring appDir = GetAppDataFolder();
    std::wstring ini = appDir + L"\\desktop_backup.ini";
    wchar_t origWall[MAX_PATH] = {0};
    wchar_t style[32] = L"10";
    wchar_t tile[32] = L"0";
    GetPrivateProfileStringW(L"Desktop", L"Wallpaper", L"", origWall, MAX_PATH, ini.c_str());
    GetPrivateProfileStringW(L"Desktop", L"Style", L"10", style, 32, ini.c_str());
    GetPrivateProfileStringW(L"Desktop", L"Tile", L"0", tile, 32, ini.c_str());

    std::wstring bmpPath = appDir + L"\\win7_wallpaper.bmp";
    DeleteFileW(bmpPath.c_str());
    std::wstring settingsIni = appDir + L"\\settings.ini";
    DeleteFileW(settingsIni.c_str());

    HKEY hKey = NULL;
    if (RegOpenKeyExW(HKEY_CURRENT_USER, L"Control Panel\\Desktop", 0, KEY_SET_VALUE, &hKey) == ERROR_SUCCESS) {
        RegSetValueExW(hKey, L"WallpaperStyle", 0, REG_SZ, (const BYTE*)style, (DWORD)((wcslen(style) + 1) * sizeof(wchar_t)));
        RegSetValueExW(hKey, L"TileWallpaper", 0, REG_SZ, (const BYTE*)tile, (DWORD)((wcslen(tile) + 1) * sizeof(wchar_t)));
        RegCloseKey(hKey);
    }

    SystemParametersInfoW(SPI_SETDESKWALLPAPER, 0, (PVOID)origWall, SPIF_UPDATEINIFILE | SPIF_SENDCHANGE);
    DWORD_PTR res = 0;
    SendMessageTimeoutW(HWND_BROADCAST, WM_SETTINGCHANGE, SPI_SETDESKWALLPAPER, 0, SMTO_ABORTIFHUNG, 1000, &res);
    SHChangeNotify(SHCNE_ASSOCCHANGED, SHCNF_IDLIST, NULL, NULL);
}

static void DeleteDirectoryRecursive(const std::wstring& dir) {
    std::wstring pattern = dir + L"\\*";
    WIN32_FIND_DATAW fd;
    HANDLE hFind = FindFirstFileW(pattern.c_str(), &fd);
    if (hFind != INVALID_HANDLE_VALUE) {
        do {
            if (wcscmp(fd.cFileName, L".") == 0 || wcscmp(fd.cFileName, L"..") == 0) continue;
            std::wstring full = dir + L"\\" + fd.cFileName;
            if (fd.dwFileAttributes & FILE_ATTRIBUTE_DIRECTORY) {
                DeleteDirectoryRecursive(full);
            } else {
                SetFileAttributesW(full.c_str(), FILE_ATTRIBUTE_NORMAL);
                DeleteFileW(full.c_str());
            }
        } while (FindNextFileW(hFind, &fd));
        FindClose(hFind);
    }
    RemoveDirectoryW(dir.c_str());
}

static void PerformCompleteSelfUninstall() {
    if (g_mouseHook) {
        UnhookWindowsHookEx(g_mouseHook);
        g_mouseHook = NULL;
    }
    RestoreOriginalDesktopState();
    if (g_hLive) {
        DestroyWindow(g_hLive);
        g_hLive = NULL;
    }
    DeleteDirectoryRecursive(GetAppDataFolder());
    Shell_NotifyIconW(NIM_DELETE, &g_nid);

    wchar_t exePath[MAX_PATH] = {0};
    GetModuleFileNameW(NULL, exePath, MAX_PATH);
    wchar_t shortExe[MAX_PATH] = {0};
    if (GetShortPathNameW(exePath, shortExe, MAX_PATH) == 0) {
        wcscpy(shortExe, exePath);
    }

    wchar_t tempDir[MAX_PATH] = {0};
    GetTempPathW(MAX_PATH, tempDir);
    std::wstring batPath = std::wstring(tempDir) + L"jf_self_delete.bat";

    int len = WideCharToMultiByte(CP_UTF8, 0, shortExe, -1, NULL, 0, NULL, NULL);
    std::string exeUtf8(len > 0 ? len - 1 : 0, '\0');
    if (len > 1) WideCharToMultiByte(CP_UTF8, 0, shortExe, -1, &exeUtf8[0], len, NULL, NULL);

    HANDLE hf = CreateFileW(batPath.c_str(), GENERIC_WRITE, 0, NULL, CREATE_ALWAYS, FILE_ATTRIBUTE_NORMAL, NULL);
    if (hf != INVALID_HANDLE_VALUE) {
        std::string script =
            "@echo off\r\n"
            "chcp 65001 > nul\r\n"
            "set /a count=0\r\n"
            ":retry\r\n"
            "ping 127.0.0.1 -n 2 > nul\r\n"
            "del /f /q \"" + exeUtf8 + "\" > nul 2>&1\r\n"
            "if exist \"" + exeUtf8 + "\" (\r\n"
            "  set /a count+=1\r\n"
            "  if %count% lss 12 goto retry\r\n"
            ")\r\n"
            "del /f /q \"%~f0\" > nul 2>&1\r\n";
        DWORD written = 0;
        WriteFile(hf, script.c_str(), (DWORD)script.size(), &written, NULL);
        CloseHandle(hf);

        std::wstring cmdLine = L"cmd.exe /c \"" + batPath + L"\"";
        std::vector<wchar_t> cmdBuf(cmdLine.begin(), cmdLine.end());
        cmdBuf.push_back(0);
        STARTUPINFOW si;
        PROCESS_INFORMATION pi;
        ZeroMemory(&si, sizeof(si));
        ZeroMemory(&pi, sizeof(pi));
        si.cb = sizeof(si);
        if (CreateProcessW(NULL, &cmdBuf[0], NULL, NULL, FALSE, CREATE_NO_WINDOW, NULL, NULL, &si, &pi)) {
            CloseHandle(pi.hThread);
            CloseHandle(pi.hProcess);
        }
    }

    if (g_hMain) {
        DestroyWindow(g_hMain);
        g_hMain = NULL;
    }
    ExitProcess(0);
}

static bool IsPointOnDesktop(POINT pt) {
    HWND hwnd = WindowFromPoint(pt);
    if (!hwnd) return false;
    wchar_t cls[128] = {0};
    GetClassNameW(hwnd, cls, 128);
    return wcscmp(cls, L"SysListView32") == 0 ||
           wcscmp(cls, L"WorkerW") == 0 ||
           wcscmp(cls, L"Progman") == 0 ||
           wcscmp(cls, L"SHELLDLL_DefView") == 0;
}

static LRESULT CALLBACK LowLevelMouseProc(int nCode, WPARAM wParam, LPARAM lParam) {
    if (nCode >= 0 && wParam == WM_LBUTTONDOWN && g_hLive && IsWindowVisible(g_hLive)) {
        MSLLHOOKSTRUCT* ms = (MSLLHOOKSTRUCT*)lParam;
        if (IsPointOnDesktop(ms->pt)) {
            PostMessageW(g_hLive, WM_DESKTOP_CLICK, (WPARAM)ms->pt.x, (LPARAM)ms->pt.y);
        }
    }
    return CallNextHookEx(g_mouseHook, nCode, wParam, lParam);
}

// ---------------------------------------------------------------------------
// Live Desktop Wallpaper Window (attached strictly behind desktop icons)
// ---------------------------------------------------------------------------
static LRESULT CALLBACK LiveWndProc(HWND hwnd, UINT msg, WPARAM wParam, LPARAM lParam) {
    switch (msg) {
        case WM_DESKTOP_CLICK: {
            int sx = (int)(short)LOWORD(wParam);
            int sy = (int)(short)LOWORD(lParam);
            RECT rc;
            GetClientRect(hwnd, &rc);
            int w = rc.right - rc.left;
            int h = rc.bottom - rc.top;
            if (w > 1 && h > 1) {
                g_mouseXNorm = (float)sx / (float)w;
                g_mouseYNorm = (float)sy / (float)h;
            }
            g_engine->SpawnClickBurst((float)sx, (float)sy, g_clickEffect);
            return 0;
        }
        case WM_ERASEBKGND:
            return 1;
        case WM_PAINT: {
            PAINTSTRUCT ps;
            HDC hdc = BeginPaint(hwnd, &ps);
            RECT rc;
            GetClientRect(hwnd, &rc);
            int w = rc.right - rc.left;
            int h = rc.bottom - rc.top;
            if (w > 1 && h > 1) {
                HDC memDc = CreateCompatibleDC(hdc);
                HBITMAP hBmp = CreateCompatibleBitmap(hdc, w, h);
                HGDIOBJ old = SelectObject(memDc, hBmp);
                {
                    Graphics g(memDc);
                    const WallpaperEntry& item = g_engine->FindById(g_selectedId);
                    g_engine->RenderScene(g, w, h, item, g_timeSec, g_mouseXNorm, g_mouseYNorm, true);
                    g_engine->RenderClickBursts(g);
                }
                BitBlt(hdc, 0, 0, w, h, memDc, 0, 0, SRCCOPY);
                SelectObject(memDc, old);
                DeleteObject(hBmp);
                DeleteDC(memDc);
            }
            EndPaint(hwnd, &ps);
            return 0;
        }
    }
    return DefWindowProcW(hwnd, msg, wParam, lParam);
}

// ---------------------------------------------------------------------------
// Live Preview Canvas inside Main Window
// ---------------------------------------------------------------------------
static LRESULT CALLBACK PreviewWndProc(HWND hwnd, UINT msg, WPARAM wParam, LPARAM lParam) {
    switch (msg) {
        case WM_LBUTTONDOWN: {
            int x = (int)(short)LOWORD(lParam);
            int y = (int)(short)HIWORD(lParam);
            g_engine->SpawnClickBurst((float)x, (float)y, g_clickEffect);
            InvalidateRect(hwnd, NULL, FALSE);
            return 0;
        }
        case WM_ERASEBKGND:
            return 1;
        case WM_PAINT: {
            PAINTSTRUCT ps;
            HDC hdc = BeginPaint(hwnd, &ps);
            RECT rc;
            GetClientRect(hwnd, &rc);
            int w = rc.right - rc.left;
            int h = rc.bottom - rc.top;
            if (w > 1 && h > 1) {
                HDC memDc = CreateCompatibleDC(hdc);
                HBITMAP hBmp = CreateCompatibleBitmap(hdc, w, h);
                HGDIOBJ old = SelectObject(memDc, hBmp);
                {
                    Graphics g(memDc);
                    const WallpaperEntry& item = g_engine->FindById(g_selectedId);
                    g_engine->RenderScene(g, w, h, item, g_timeSec, 0.5f, 0.45f, true);
                    g_engine->RenderClickBursts(g);
                }
                BitBlt(hdc, 0, 0, w, h, memDc, 0, 0, SRCCOPY);
                SelectObject(memDc, old);
                DeleteObject(hBmp);
                DeleteDC(memDc);
            }
            EndPaint(hwnd, &ps);
            return 0;
        }
    }
    return DefWindowProcW(hwnd, msg, wParam, lParam);
}

// ---------------------------------------------------------------------------
// UI Actions & Helpers
// ---------------------------------------------------------------------------
static void RefreshWallpaperList() {
    wchar_t qBuf[128] = {0};
    GetWindowTextW(g_hSearch, qBuf, 128);
    CharLowerW(qBuf);
    std::wstring query = qBuf;

    int catIdx = (int)SendMessageW(g_hCatCombo, CB_GETCURSEL, 0, 0);
    if (catIdx < 0) catIdx = 0;

    SendMessageW(g_hWallList, LB_RESETCONTENT, 0, 0);
    g_filteredIds.clear();

    const std::vector<WallpaperEntry>& all = g_engine->GetAll();
    for (size_t i = 0; i < all.size(); ++i) {
        const WallpaperEntry& w = all[i];
        bool matchCat =
            (catIdx == 0) ||
            (catIdx == 1 && w.category == CAT_LIVE) ||
            (catIdx == 2 && w.category == CAT_STATIC) ||
            (catIdx == 3 && w.category == CAT_ANIMATED);

        std::wstring lowerTitle = w.title;
        if (!lowerTitle.empty()) CharLowerW(&lowerTitle[0]);
        bool matchQ = query.empty() || (lowerTitle.find(query) != std::wstring::npos);

        if (matchCat && matchQ) {
            g_filteredIds.push_back(w.id);
            wchar_t line[200];
            swprintf(line, 200, L"[#%d] %ls", w.id, w.title.c_str());
            SendMessageW(g_hWallList, LB_ADDSTRING, 0, (LPARAM)line);
        }
    }
}

static void AttachLiveWallpaperToDesktop() {
    SaveActiveSelectionSettings();
    HWND workerW = GetDesktopWorkerW(true);
    if (workerW && g_hLive) {
        SetParent(g_hLive, workerW);
    }
    int w = GetSystemMetrics(SM_CXSCREEN);
    int h = GetSystemMetrics(SM_CYSCREEN);
    SetWindowPos(g_hLive, NULL, 0, 0, w, h, SWP_SHOWWINDOW | SWP_NOACTIVATE);
}

static void ApplyStaticWallpaperNow() {
    SaveActiveSelectionSettings();
    const WallpaperEntry& item = g_engine->FindById(g_selectedId);
    std::wstring bmpPath = GetAppDataFolder() + L"\\win7_wallpaper.bmp";

    int w = GetSystemMetrics(SM_CXSCREEN);
    int h = GetSystemMetrics(SM_CYSCREEN);
    if (g_engine->SaveStaticWallpaperBmp(item, w, h, bmpPath)) {
        DetachLiveWallpaperFromDesktop();
        SystemParametersInfoW(SPI_SETDESKWALLPAPER, 0, (PVOID)bmpPath.c_str(), SPIF_UPDATEINIFILE | SPIF_SENDCHANGE);
        SetWindowTextW(g_hStatusLabel, L"Haqiqiy statik fon Windows 7 ish stoliga o'rnatildi!");
    } else {
        MessageBoxW(g_hMain, L"Fon rasmini saqlashda xatolik yuz berdi.", L"Jonli Fon", MB_ICONERROR);
    }
}

static bool IsStartupEnabled() {
    HKEY hKey = NULL;
    bool exists = false;
    if (RegOpenKeyExW(HKEY_CURRENT_USER, L"Software\\Microsoft\\Windows\\CurrentVersion\\Run", 0, KEY_QUERY_VALUE, &hKey) == ERROR_SUCCESS) {
        DWORD type = 0, sz = 0;
        if (RegQueryValueExW(hKey, L"JonliFonWin7", NULL, &type, NULL, &sz) == ERROR_SUCCESS) {
            exists = true;
        }
        RegCloseKey(hKey);
    }
    return exists;
}

static HWND MakeControl(const wchar_t* cls, const wchar_t* text, DWORD style, DWORD exStyle,
                        int x, int y, int w, int h, HWND parent, int id) {
    HWND hw = CreateWindowExW(exStyle, cls, text, style, x, y, w, h, parent, (HMENU)(INT_PTR)id, GetModuleHandleW(NULL), NULL);
    if (hw && g_uiFont) SendMessageW(hw, WM_SETFONT, (WPARAM)g_uiFont, TRUE);
    return hw;
}

// ---------------------------------------------------------------------------
// Main Control Window
// ---------------------------------------------------------------------------
static LRESULT CALLBACK MainWndProc(HWND hwnd, UINT msg, WPARAM wParam, LPARAM lParam) {
    switch (msg) {
        case WM_CREATE: {
            g_bgBrush = CreateSolidBrush(RGB(10, 17, 32));
            g_panelBrush = CreateSolidBrush(RGB(19, 30, 54));
            g_uiFont = CreateFontW(-13, 0, 0, 0, FW_NORMAL, FALSE, FALSE, FALSE, DEFAULT_CHARSET,
                                   OUT_DEFAULT_PRECIS, CLIP_DEFAULT_PRECIS, CLEARTYPE_QUALITY, DEFAULT_PITCH, L"Segoe UI");
            g_boldFont = CreateFontW(-15, 0, 0, 0, FW_BOLD, FALSE, FALSE, FALSE, DEFAULT_CHARSET,
                                     OUT_DEFAULT_PRECIS, CLIP_DEFAULT_PRECIS, CLEARTYPE_QUALITY, DEFAULT_PITCH, L"Segoe UI");

            HWND titleLbl = MakeControl(L"STATIC", L"Jonli Fon Studio — Windows 7 (32-bit) • 300 ta Haqiqiy Manzara",
                                        WS_CHILD | WS_VISIBLE, 0, 16, 12, 520, 24, hwnd, 0);
            SendMessageW(titleLbl, WM_SETFONT, (WPARAM)g_boldFont, TRUE);

            g_hStatusLabel = MakeControl(L"STATIC", L"Tayyor! Haqiqiy manzaralar ro'yxatdan tanlang.",
                                         WS_CHILD | WS_VISIBLE, 0, 540, 14, 380, 22, hwnd, 0);

            MakeControl(L"STATIC", L"Qidirish:", WS_CHILD | WS_VISIBLE, 0, 16, 48, 56, 22, hwnd, 0);
            g_hSearch = MakeControl(L"EDIT", L"", WS_CHILD | WS_VISIBLE | WS_BORDER | ES_AUTOHSCROLL,
                                    0, 74, 45, 220, 24, hwnd, IDC_SEARCH_EDIT);

            g_hCatCombo = MakeControl(L"COMBOBOX", L"", WS_CHILD | WS_VISIBLE | CBS_DROPDOWNLIST,
                                      0, 306, 45, 195, 200, hwnd, IDC_CAT_COMBO);
            SendMessageW(g_hCatCombo, CB_ADDSTRING, 0, (LPARAM)L"Barchasi (300)");
            SendMessageW(g_hCatCombo, CB_ADDSTRING, 0, (LPARAM)L"Jonli Fon (100)");
            SendMessageW(g_hCatCombo, CB_ADDSTRING, 0, (LPARAM)L"Fon Rasm (100)");
            SendMessageW(g_hCatCombo, CB_ADDSTRING, 0, (LPARAM)L"Animatsiyali (100)");
            SendMessageW(g_hCatCombo, CB_SETCURSEL, 0, 0);

            MakeControl(L"STATIC", L"Bosish effekti:", WS_CHILD | WS_VISIBLE, 0, 514, 48, 92, 22, hwnd, 0);
            g_hEffCombo = MakeControl(L"COMBOBOX", L"", WS_CHILD | WS_VISIBLE | CBS_DROPDOWNLIST,
                                      0, 610, 45, 195, 220, hwnd, IDC_EFF_COMBO);
            const wchar_t* effNames[5] = {
                L"Tabiiy to'lqin", L"Yorug'lik zarralari",
                L"Yomg'ir tomchilari", L"Yaproq va gullar", L"Yulduzcha"
            };
            for (int i = 0; i < 5; ++i) SendMessageW(g_hEffCombo, CB_ADDSTRING, 0, (LPARAM)effNames[i]);
            SendMessageW(g_hEffCombo, CB_SETCURSEL, 0, 0);

            // Left: 300 Wallpaper List
            g_hWallList = MakeControl(L"LISTBOX", L"", WS_CHILD | WS_VISIBLE | WS_BORDER | WS_VSCROLL | LBS_NOTIFY,
                                      0, 16, 82, 340, 456, hwnd, IDC_WALL_LIST);

            // Right: Large Live Preview + Actions + Restore / Self-Uninstall
            g_hPreview = CreateWindowExW(WS_EX_CLIENTEDGE, L"JonliFonPreviewCls", L"",
                                         WS_CHILD | WS_VISIBLE, 372, 82, 540, 326,
                                         hwnd, (HMENU)IDC_PREVIEW_BOX, GetModuleHandleW(NULL), NULL);

            MakeControl(L"BUTTON", L"Jonli Fon Qo'yish", WS_CHILD | WS_VISIBLE | BS_PUSHBUTTON,
                        0, 372, 420, 262, 42, hwnd, IDC_BTN_LIVE);
            MakeControl(L"BUTTON", L"Statik Fon Qo'yish", WS_CHILD | WS_VISIBLE | BS_PUSHBUTTON,
                        0, 650, 420, 262, 42, hwnd, IDC_BTN_STATIC);

            MakeControl(L"BUTTON", L"Asl holiga qaytarish (Oldingi fon)", WS_CHILD | WS_VISIBLE | BS_PUSHBUTTON,
                        0, 372, 470, 262, 42, hwnd, IDC_BTN_RESTORE);
            MakeControl(L"BUTTON", L"Ilovani o'chirish (Butunlay tozalash)", WS_CHILD | WS_VISIBLE | BS_PUSHBUTTON,
                        0, 650, 470, 262, 42, hwnd, IDC_BTN_UNINSTALL);

            g_hStartupChk = MakeControl(L"BUTTON", L"Windows 7 yoqilganda avtomatik ishga tushirish",
                                        WS_CHILD | WS_VISIBLE | BS_AUTOCHECKBOX,
                                        0, 372, 520, 360, 22, hwnd, IDC_STARTUP_CHK);
            if (IsStartupEnabled()) {
                SendMessageW(g_hStartupChk, BM_SETCHECK, BST_CHECKED, 0);
            }

            RefreshWallpaperList();
            SendMessageW(g_hWallList, LB_SETCURSEL, 0, 0);

            SetTimer(hwnd, 1, 33, NULL);
            return 0;
        }
        case WM_CTLCOLORSTATIC:
        case WM_CTLCOLORBTN: {
            HDC hdc = (HDC)wParam;
            SetTextColor(hdc, RGB(240, 248, 255));
            SetBkColor(hdc, RGB(10, 17, 32));
            return (LRESULT)g_bgBrush;
        }
        case WM_CTLCOLORLISTBOX:
        case WM_CTLCOLOREDIT: {
            HDC hdc = (HDC)wParam;
            SetTextColor(hdc, RGB(240, 248, 255));
            SetBkColor(hdc, RGB(19, 30, 54));
            return (LRESULT)g_panelBrush;
        }
        case WM_TIMER: {
            g_timeSec += 0.033f;
            const WallpaperEntry& item = g_engine->FindById(g_selectedId);
            int w = GetSystemMetrics(SM_CXSCREEN);
            int h = GetSystemMetrics(SM_CYSCREEN);
            g_engine->StepParticles(0.033f, w, h, item.atmos);

            if (g_hLive && IsWindowVisible(g_hLive)) InvalidateRect(g_hLive, NULL, FALSE);
            if (g_hPreview && IsWindowVisible(hwnd)) InvalidateRect(g_hPreview, NULL, FALSE);
            return 0;
        }
        case WM_COMMAND: {
            int id = LOWORD(wParam);
            int code = HIWORD(wParam);
            if (id == IDC_SEARCH_EDIT && code == EN_CHANGE) {
                RefreshWallpaperList();
            } else if (id == IDC_CAT_COMBO && code == CBN_SELCHANGE) {
                RefreshWallpaperList();
            } else if (id == IDC_EFF_COMBO && code == CBN_SELCHANGE) {
                int eff = (int)SendMessageW(g_hEffCombo, CB_GETCURSEL, 0, 0);
                if (eff >= 0 && eff <= 4) g_clickEffect = (ClickEffectType)eff;
            } else if (id == IDC_WALL_LIST && code == LBN_SELCHANGE) {
                int idx = (int)SendMessageW(g_hWallList, LB_GETCURSEL, 0, 0);
                if (idx >= 0 && idx < (int)g_filteredIds.size()) {
                    g_selectedId = g_filteredIds[idx];
                    const WallpaperEntry& item = g_engine->FindById(g_selectedId);
                    SetWindowTextW(g_hStatusLabel, item.title.c_str());
                }
            } else if (id == IDC_BTN_LIVE) {
                AttachLiveWallpaperToDesktop();
                SetWindowTextW(g_hStatusLabel, L"Haqiqiy manzara jonli fon qilib qo'yildi!");
            } else if (id == IDC_BTN_STATIC) {
                ApplyStaticWallpaperNow();
            } else if (id == IDC_BTN_RESTORE) {
                RestoreOriginalDesktopState();
                SetWindowTextW(g_hStatusLabel, L"Kompyuteringiz oldingi asl fon rasmiga qaytarildi!");
                MessageBoxW(hwnd, L"Ekranga qo'yilgan barcha o'zgarishlar o'chirilib, oldingi asl Windows 7 fon rasmingiz tiklandi!", L"Jonli Fon", MB_ICONINFORMATION);
            } else if (id == IDC_BTN_UNINSTALL) {
                int ans = MessageBoxW(
                    hwnd,
                    L"Ilova ekranga qo'shgan barcha narsalarni o'chirib, oldingi fon rasmingizni qaytaradi, barcha fayllarni tozalaydi va o'zini (.exe) avtomatik o'chirib tashlaydi.\n\nDavom etasizmi?",
                    L"Ilovani butunlay o'chirish",
                    MB_YESNO | MB_ICONWARNING);
                if (ans == IDYES) {
                    PerformCompleteSelfUninstall();
                }
            } else if (id == IDC_STARTUP_CHK) {
                bool on = (SendMessageW(g_hStartupChk, BM_GETCHECK, 0, 0) == BST_CHECKED);
                ToggleWindowsStartup(on);
            } else if (id == ID_TRAY_OPEN) {
                ShowWindow(hwnd, SW_RESTORE);
                SetForegroundWindow(hwnd);
            } else if (id == ID_TRAY_EXIT) {
                DestroyWindow(hwnd);
            }
            return 0;
        }
        case WM_TRAYICON: {
            if (lParam == WM_LBUTTONDBLCLK) {
                ShowWindow(hwnd, SW_RESTORE);
                SetForegroundWindow(hwnd);
            } else if (lParam == WM_RBUTTONUP) {
                POINT pt;
                GetCursorPos(&pt);
                HMENU menu = CreatePopupMenu();
                AppendMenuW(menu, MF_STRING, ID_TRAY_OPEN, L"Jonli Fon oynasini ochish");
                AppendMenuW(menu, MF_STRING, ID_TRAY_EXIT, L"Chiqish");
                SetForegroundWindow(hwnd);
                TrackPopupMenu(menu, TPM_RIGHTBUTTON, pt.x, pt.y, 0, hwnd, NULL);
                DestroyMenu(menu);
            }
            return 0;
        }
        case WM_CLOSE:
            ShowWindow(hwnd, SW_HIDE);
            return 0;
        case WM_DESTROY:
            KillTimer(hwnd, 1);
            DetachLiveWallpaperFromDesktop();
            Shell_NotifyIconW(NIM_DELETE, &g_nid);
            if (g_bgBrush) DeleteObject(g_bgBrush);
            if (g_panelBrush) DeleteObject(g_panelBrush);
            if (g_uiFont) DeleteObject(g_uiFont);
            if (g_boldFont) DeleteObject(g_boldFont);
            PostQuitMessage(0);
            return 0;
    }
    return DefWindowProcW(hwnd, msg, wParam, lParam);
}

// ---------------------------------------------------------------------------
// WinMain Entry Point
// ---------------------------------------------------------------------------
int WINAPI wWinMain(HINSTANCE hInstance, HINSTANCE, LPWSTR lpCmdLine, int nCmdShow) {
    CoInitializeEx(NULL, COINIT_APARTMENTTHREADED);
    INITCOMMONCONTROLSEX icc = { sizeof(icc), ICC_STANDARD_CLASSES | ICC_WIN95_CLASSES };
    InitCommonControlsEx(&icc);

    ULONG_PTR gdiplusToken = 0;
    GdiplusStartupInput gdiInput;
    GdiplusStartup(&gdiplusToken, &gdiInput, NULL);

    SaveInitialDesktopBackupIfNeeded();
    LoadActiveSelectionSettings();

    g_engine = new WallpaperEngine();

    WNDCLASSEXW wcLive = {0};
    wcLive.cbSize = sizeof(wcLive);
    wcLive.lpfnWndProc = LiveWndProc;
    wcLive.hInstance = hInstance;
    wcLive.lpszClassName = L"JonliFonLiveCls";
    RegisterClassExW(&wcLive);

    WNDCLASSEXW wcPrev = {0};
    wcPrev.cbSize = sizeof(wcPrev);
    wcPrev.lpfnWndProc = PreviewWndProc;
    wcPrev.hInstance = hInstance;
    wcPrev.hCursor = LoadCursorW(NULL, IDC_HAND);
    wcPrev.lpszClassName = L"JonliFonPreviewCls";
    RegisterClassExW(&wcPrev);

    WNDCLASSEXW wcMain = {0};
    wcMain.cbSize = sizeof(wcMain);
    wcMain.lpfnWndProc = MainWndProc;
    wcMain.hInstance = hInstance;
    wcMain.hIcon = LoadIconW(NULL, IDI_APPLICATION);
    wcMain.hCursor = LoadCursorW(NULL, IDC_ARROW);
    wcMain.hbrBackground = CreateSolidBrush(RGB(10, 17, 32));
    wcMain.lpszClassName = L"JonliFonMainCls";
    RegisterClassExW(&wcMain);

    int scrW = GetSystemMetrics(SM_CXSCREEN);
    int scrH = GetSystemMetrics(SM_CYSCREEN);

    g_hLive = CreateWindowExW(WS_EX_TOOLWINDOW | WS_EX_NOACTIVATE, L"JonliFonLiveCls", L"",
                              WS_POPUP, 0, 0, scrW, scrH, NULL, NULL, hInstance, NULL);
    bool autoLive = (lpCmdLine != NULL && wcsstr(lpCmdLine, L"--live") != NULL);
    if (autoLive) {
        AttachLiveWallpaperToDesktop();
    }

    g_hMain = CreateWindowExW(0, L"JonliFonMainCls", L"Jonli Fon Studio — Windows 7 (32-bit)",
                              WS_OVERLAPPED | WS_CAPTION | WS_SYSMENU | WS_MINIMIZEBOX,
                              CW_USEDEFAULT, CW_USEDEFAULT, 945, 590, NULL, NULL, hInstance, NULL);

    ZeroMemory(&g_nid, sizeof(g_nid));
    g_nid.cbSize = sizeof(g_nid);
    g_nid.hWnd = g_hMain;
    g_nid.uID = 1;
    g_nid.uFlags = NIF_ICON | NIF_MESSAGE | NIF_TIP;
    g_nid.uCallbackMessage = WM_TRAYICON;
    g_nid.hIcon = LoadIconW(NULL, IDI_APPLICATION);
    wcscpy(g_nid.szTip, L"Jonli Fon Studio (300 ta haqiqiy fon)");
    Shell_NotifyIconW(NIM_ADD, &g_nid);

    g_mouseHook = SetWindowsHookExW(WH_MOUSE_LL, LowLevelMouseProc, hInstance, 0);

    ShowWindow(g_hMain, nCmdShow);
    UpdateWindow(g_hMain);

    MSG msg;
    while (GetMessageW(&msg, NULL, 0, 0) > 0) {
        TranslateMessage(&msg);
        DispatchMessageW(&msg);
    }

    if (g_mouseHook) UnhookWindowsHookEx(g_mouseHook);
    if (g_hLive) {
        DetachLiveWallpaperFromDesktop();
        DestroyWindow(g_hLive);
    }

    delete g_engine;
    GdiplusShutdown(gdiplusToken);
    CoUninitialize();
    return 0;
}
