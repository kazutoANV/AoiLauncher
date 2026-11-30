# 🌸 Aoi Launcher

> Android uchun Minecraft: Java Edition launcher'i. Yumshoq, zamonaviy va anime uslubidagi dizayn bilan. ✨

---

## ✨ Asosiy imkoniyatlar

| 🧩 Bo'lim | 📝 Nima qiladi |
|---|---|
| 🏠 **Bosh** | Tanlangan versiya, akkaunt va "Launch" tugmasi. Ikki xil ko'rinish: yon karta yoki markaz. |
| 🎮 **Versiya** | Mojang'ning rasmiy versiyalari (📦 Vanilla). Relizlar va snapshotlar. Fabric, Quilt, Forge, NeoForge tanlovi. |
| 🧩 **Modlar** | Mahalliy modlarni yoqish/o'chirish. Modrinth'dan qidirish va yuklab olish (🖼️ mod ikonkalari bilan). |
| 👤 **Akkaunt** | 🧑 Offline akkaunt yaratish, akkauntlar orasida tanlash va o'chirish. Microsoft va Auth tayyorlanmoqda. |
| 🗂️ **Profillar** | Nom va versiya bilan profil yaratish. Profilni tanlaganda uning versiyasi qo'llanadi. |
| 🎨 **Mavzular** | 🟢 Yashil, 🌸 Sakura, 🌊 Okean ranglari. Qorong'u va yorug' rejim. |
| 🖥️ **Renderer** | Ekran o'lchami, to'liq ekran, grafika API (OpenGL / Vulkan). |
| 🎯 **Boshqaruv** | Sichqoncha sezgirligi, virtual sichqoncha, giroskop. |
| 🎮 **Gamepad** | Gamepad boshqaruvini yoqish yoki o'chirish. |
| ⚙️ **O'yin sozlamalari** | Versiya izolyatsiyasi, JVM argumentlari, loglar. |
| 🗃️ **Fayl menejeri** | Ilovaning o'z papkasini ko'rish, papka yaratish va fayllarni o'chirish. |
| 🚀 **Launcher sozlamalari** | Animatsiya tezligi, fon, log saqlash muddati, bosh sahifa ko'rinishi. |

---

## 📥 Yuklab olish jarayoni

Versiya bo'limida **⬇️ Tanlangan versiyani yuklash** tugmasini bosing. Yuklash davomida ko'rinadi:

- 📦 **Hajm**: necha MB yuklangani va jami hajm
- 📊 **Foiz**: progress bar bilan
- 🚀 **Tezlik**: KB/s yoki MB/s
- ⏱️ **Qolgan vaqt**: sekund yoki daqiqa
- 📍 **Bosqich va fayl**: hozir qaysi fayl yuklanayotgani

Yuklash quyidagilarni oladi:
1. 📄 Versiya JSON fayli
2. 🎮 `client.jar` (asosiy o'yin fayli)
3. 📚 Kutubxonalar (`libraries/`)
4. 🖼️ Assetlar (`assets/`)

Har bir fayl **SHA-1** bilan tekshiriladi. Mos kelmasa, fayl saqlanmaydi. ✅ Allaqachon yuklangan fayllar qayta yuklanmaydi.

---

## 🧩 Modlar

- 🔍 **Modrinth** ochiq API orqali qidiriladi (kalit kerak emas).
- 🧱 Loader tanlanadi: `fabric`, `forge`, `neoforge`, `quilt`.
- 🖼️ Natijalarda mod ikonkasi ko'rinadi.
- 📂 Yuklangan mod `versions/<versiya>/mods/` papkasiga tushadi.
- 🔀 Yoqish/o'chirish fayl nomini `.jar` ↔ `.jar.disabled` qilib o'zgartiradi.

---

## 🗺️ Yo'l xaritasi

- ✅ Mojang versiyalar ro'yxati
- ✅ O'yin fayllarini yuklash (bayt progress, SHA-1)
- ✅ Modrinth qidirish va modlar
- ✅ Fabric va Quilt versiyalarini filtrlash
- ✅ Fabric/Quilt loader o'rnatish
- 🔜 Forge va NeoForge o'rnatuvchisi (Java kerak)
- 🔜 Java runtime tanlash va o'rnatish
- 🔜 O'yinni ishga tushirish
- 🔜 Microsoft akkaunt bilan kirish
- 🔜 Mahalliy modlarga ikonka

---

## 📲 O'rnatish

1. 📦 `AoiLauncher_v2.zip` ni GitHub'ga yuklang va **Actions → Build APK** ni ishga tushiring.
2. 📥 Build tugagach, **Artifacts** dan `app-debug` ni yuklab oling.
3. 📱 Telefonda APK'ni o'rnating ("Noma'lum manbalardan o'rnatish" ruxsatini bering).
4. 🌐 Versiyalar va modlar uchun internet ulanishi kerak.

---

## 🤝 Hamkorlik va muallif

- 👨‍💻 **Yaratuvchi va hamkorlik:** kazutoANV
- 🧩 **Asosiy loyiha:** [Zalith Launcher 2](https://github.com/ZalithLauncher/ZalithLauncher2) (MovTery va hissa qo'shganlar)
- ⚠️ Bu **rasmiy bo'lmagan o'zgartirilgan versiya**. Ilova ichida ham shu yozuv ko'rsatiladi.

## ⚖️ Litsenziya

Bu loyiha **GNU GPL v3** ostida. 📜

Asosiy loyiha: [Zalith Launcher 2](https://github.com/ZalithLauncher/ZalithLauncher2), muallif **MovTery** va hissa qo'shganlar (2025–2026). Hozircha ilovada Zalith kodi nusxalanmagan, GPL shartlari hozircha to'liq qo'llanmaydi. Kod nusxalanganda ⚠️ "Rasmiy bo'lmagan o'zgartirilgan versiya" yozuvi qaytadi.

Batafsil: [LICENSE](LICENSE) va [NOTICE.md](NOTICE.md).

---

## 🙏 Minnatdorchilik

- 🎮 **Mojang** — Minecraft va ochiq versiya API'si
- 🧩 **Modrinth** — mod katalogi API'si
- 🧱 **Fabric** va **Quilt** — loader meta API'lari
- 🌸 **Zalith Launcher 2** — ilhom manbai va asosiy loyiha

---

Muallif: **kazutoANV** ✨
