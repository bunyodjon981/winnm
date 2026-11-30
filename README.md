# Jonli Fon — Windows 7 (32-bit x86) & Android

Ushbu loyiha ikkita to'liq yechimni o'z ichiga oladi:
1. **Android ilova (`app/`)**: 300 ta haqiqiy manzara foni (100 Jonli Fon + 100 Statik Fon Rasm + 100 Animatsiya), ekranga bosish animatsiyalari, haqiqiy Android `WallpaperService`, asl holatga qaytarish va ilovani o'chirish.
2. **Windows 7 32-bit `.exe` (`windows_app/` + `.github/workflows/build_win7_x86.yml`)**:
   - 300 ta haqiqiy tabiat va manzara fotosuratlari (100 Jonli + 100 Statik + 100 Animatsiya)
   - `WorkerW` orqali Windows 7 ish stoli ikonkalarining orqasida ishlaydigan jonli fon (ekran yoki ikonkalarning ustiga qor yog'maydi, ikonkalar o'zgartirilmaydi)
   - Sichqoncha bilan ish stoliga bosganda real vaqt animatsiyalari (`WH_MOUSE_LL`)
   - **Asl holiga qaytarish**: ilova ekranga qo'shgan barcha elementlarni olib tashlab, kompyuterning oldingi asl fon rasmini tiklash
   - **Ilovani o'chirish**: barcha sozlama/fayllarni tozalab, oldingi fonni qaytarib, `.exe` faylni avtomatik o'chirib tashlash

## GitHub orqali `.exe` olish yo'riqnomasi
1. ZIP faylni GitHub repozitoriyangizga yuklang (`git push`).
2. GitHub'da **Actions** bo'limini oching.
3. **Build Windows 7 32-bit EXE** workflow tugagach, **Artifacts** bo'limidan `JonliFon-Win7-32bit-EXE` ni yuklab oling — ichida tayyor `JonliFon_Win7_32bit.exe` bo'ladi.
