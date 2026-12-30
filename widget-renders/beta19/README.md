# beta.19 Widget Studio renders

Settings › Widget Studio with live Glance previews, English (`en_*`) and Bangla (`bn_*`).
Produced by Robolectric native graphics (`phase27/WidgetStudioRenderTest` and `phase23/LocaleRenderTest`).

- `en_11_widget_studio.png` / `bn_11_widget_studio.png` — full studio screen (360×780 dp, xhdpi).
- `en_studio_preview_crop.png` / `bn_studio_preview_crop.png` — first preview card area.
- `contact-sheet.jpg` — English beside Bangla.

beta.19 fixes blank studio previews (serialized Glance bitmap render). Bangla uses Latin `am` / `pm` with Bangla digits.
