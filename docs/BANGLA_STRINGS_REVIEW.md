# Bangla strings review (beta.17)

All 1271 English / Bangla pairs in the app (plural forms counted separately), grouped by key prefix. Sources: `app/src/main/res/values/strings.xml` and `app/src/main/res/values-bn/strings.xml`.

Each entry is a list item with English on one line and Bangla below it, so long text wraps on a phone instead of being cut off at the edge of a wide table.

Placeholders such as `%1$s` and `%2$d` are filled in by the app and must stay in any corrected translation. `%%` prints a percent sign. Keys starting with `date_` are date patterns, not text. Changes in this release are listed in `docs/BANGLA_FIXES_beta17.md`.

## Terms used

- Fajr: ফজর
- Dhuhr: যোহর
- Asr: আসর
- Maghrib: মাগরিব
- Isha: এশা
- Jumu'ah: জুমআ
- Sunrise: সূর্যোদয়
- Tahajjud: তাহাজ্জুদ
- Qada: কাযা
- Nafl: নফল
- Sunnah: সুন্নত
- Fard: ফরজ
- Witr: বিতর
- Iqamah: ইকামত
- Adhan: আযান
- Prayer: নামাজ
- Qibla: কিবলা
- Tasbih: তাসবিহ
- Dhikr: যিকির
- Durud / Salawat: দরুদ
- Istighfar: ইস্তিগফার
- Quran: কুরআন
- Ruqyah: রুকইয়াহ
- Mosque: মসজিদ
- Streak: ধারাবাহিকতা
- AM / PM: এএম / পিএম
- Hijri date: হিজরি তারিখ

## widget

- EN: Next prayer with live countdown  
  BN: পরবর্তী নামাজ ও চলমান কাউন্টডাউন  
  `widget_desc_next`
- EN: All five prayers in a row with the hijri day  
  BN: এক সারিতে পাঁচ ওয়াক্ত নামাজ ও হিজরি তারিখ  
  `widget_desc_wide`
- EN: Next prayer plus today's progress and streak  
  BN: পরবর্তী নামাজ, আজকের অগ্রগতি ও ধারাবাহিকতা  
  `widget_desc_streak`
- EN: Tap a prayer to mark it prayed and keep your streak  
  BN: নামাজে ট্যাপ করে আদায় চিহ্নিত করুন এবং ধারাবাহিকতা ধরে রাখুন  
  `widget_desc_tracker`
- EN: Dashboard: ring countdown, all prayers, hijri date and streak  
  BN: ড্যাশবোর্ড: বৃত্তাকার কাউন্টডাউন, সব নামাজ, হিজরি তারিখ ও ধারাবাহিকতা  
  `widget_desc_large`
- EN: Just the next prayer, as text  
  BN: শুধু পরবর্তী নামাজ, লেখা আকারে  
  `widget_desc_minimal`
- EN: Customize widget  
  BN: উইজেট সাজান  
  `widget_customize`
- EN: Tasbih counter  
  BN: তাসবিহ কাউন্টার  
  `widget_tasbih`
- EN: Adhan + Iqamah  
  BN: আযান + ইকামত  
  `widget_iqamah`
- EN: Start time  
  BN: শুরুর সময়  
  `widget_start_time`
- EN: Iqamah time  
  BN: ইকামতের সময়  
  `widget_iqamah_time`
- EN: Both  
  BN: দুটোই  
  `widget_both`
- EN: Glass  
  BN: গ্লাস  
  `widget_glass`
- EN: Solid  
  BN: সলিড  
  `widget_solid`
- EN: Minimal  
  BN: মিনিমাল  
  `widget_minimal`
- EN: Gradient  
  BN: গ্রেডিয়েন্ট  
  `widget_gradient`
- EN: Light  
  BN: লাইট  
  `widget_light`
- EN: Top  
  BN: ওপরে  
  `widget_top`
- EN: Center  
  BN: মাঝে  
  `widget_center`
- EN: Bottom  
  BN: নিচে  
  `widget_bottom`
- EN: Above tick  
  BN: টিকের ওপরে  
  `widget_above_tick`
- EN: Below tick  
  BN: টিকের নিচে  
  `widget_below_tick`
- EN: Regular  
  BN: সাধারণ  
  `widget_regular`
- EN: Medium  
  BN: মাঝারি  
  `widget_medium`
- EN: Bold  
  BN: গাঢ়  
  `widget_bold`
- EN: Follow app  
  BN: অ্যাপ অনুযায়ী  
  `widget_follow_app`
- EN: On  
  BN: চালু  
  `widget_on`
- EN: Next prayer  
  BN: পরবর্তী নামাজ  
  `widget_kind_next_prayer`
- EN: 2×2 · next prayer, time and live countdown  
  BN: ২×২ · পরবর্তী নামাজ, সময় ও চলমান কাউন্টডাউন  
  `widget_kind_desc_next_small`
- EN: All prayers  
  BN: সব নামাজ  
  `widget_kind_all_prayers`
- EN: 4×1 · all five prayers in a row with the hijri day  
  BN: ৪×১ · এক সারিতে পাঁচ ওয়াক্ত নামাজ ও হিজরি তারিখ  
  `widget_kind_desc_all_wide`
- EN: Next + streak  
  BN: পরবর্তী নামাজ + ধারাবাহিকতা  
  `widget_kind_next_streak`
- EN: 3×2 · next prayer, today's progress and streak  
  BN: ৩×২ · পরবর্তী নামাজ, আজকের অগ্রগতি ও ধারাবাহিকতা  
  `widget_kind_desc_next_streak`
- EN: Streak tracker  
  BN: ধারাবাহিকতা ট্র্যাকার  
  `widget_kind_streak_tracker`
- EN: 4×1 · tap a prayer to mark it prayed  
  BN: ৪×১ · আদায় চিহ্নিত করতে নামাজে ট্যাপ করুন  
  `widget_kind_desc_tracker`
- EN: Dashboard  
  BN: ড্যাশবোর্ড  
  `widget_kind_dashboard`
- EN: 4×3 · ring, all prayers, hijri date and streak  
  BN: ৪×৩ · বৃত্ত, সব নামাজ, হিজরি তারিখ ও ধারাবাহিকতা  
  `widget_kind_desc_large`
- EN: Minimal text  
  BN: মিনিমাল লেখা  
  `widget_kind_minimal_text`
- EN: Text only · next prayer on one line  
  BN: শুধু লেখা · এক লাইনে পরবর্তী নামাজ  
  `widget_kind_desc_minimal`
- EN: 2×2 · tap to count a selected daily worship  
  BN: ২×২ · নির্বাচিত দৈনিক ইবাদত গুনতে ট্যাপ করুন  
  `widget_kind_desc_tasbih`
- EN: 4×3 · all prayers with both time columns  
  BN: ৪×৩ · দুই সময়ের কলামসহ সব নামাজ  
  `widget_kind_desc_iqamah_table`
- EN: day streak  
  BN: দিন টানা  
  `widget_day_streak_one`
- EN: days streak  
  BN: দিন টানা  
  `widget_day_streak_many`
- EN: Counter  
  BN: কাউন্টার  
  `widget_counter`
- EN: %1$s accent, selected  
  BN: %1$s রং, নির্বাচিত  
  `widget_accent_selected`
- EN: %1$s accent  
  BN: %1$s রং  
  `widget_accent_desc`
- EN: Your launcher doesn't support adding widgets from apps  
  BN: আপনার লঞ্চার অ্যাপ থেকে উইজেট যোগ করা সমর্থন করে না  
  `widget_studio_your_launcher_doesn_t_support`
- EN: Add to home screen  
  BN: হোম স্ক্রিনে যোগ করুন  
  `widget_studio_add_to_home_screen`
- EN: Customize  
  BN: সাজান  
  `widget_studio_customize`
- EN: Placed widget %1$s  
  BN: বসানো উইজেট %1$s  
  `widget_studio_placed_widget`
- EN: Add a widget from your home screen (long-press → Widgets → Prayer App) or with the button below. Each widget has its own theme, transparency, sizes and spacing.  
  BN: হোম স্ক্রিন থেকে (চেপে ধরুন → উইজেট → Prayer App) অথবা নিচের বাটন দিয়ে উইজেট যোগ করুন। প্রতিটি উইজেটের নিজস্ব থিম, স্বচ্ছতা, আকার ও ফাঁকা জায়গা আছে।  
  `widget_studio_add_a_widget_from_your`
- EN: Couldn't load widget previews. Try again later.  
  BN: উইজেটের প্রিভিউ লোড করা যায়নি। পরে আবার চেষ্টা করুন।  
  `widget_studio_couldn_t_load_widget_previews`
- EN: Couldn't load the widget settings. Close and try again.  
  BN: উইজেটের সেটিংস লোড করা যায়নি। বন্ধ করে আবার চেষ্টা করুন।  
  `widget_config_activity_couldn_t_load_the_widget`
- EN: Abbreviated names  
  BN: সংক্ষিপ্ত নাম  
  `widget_config_abbreviated_names`
- EN: All prayers with icons and times, even when the launcher reports a small size  
  BN: লঞ্চার ছোট আকার জানালেও আইকন ও সময়সহ সব নামাজ  
  `widget_config_all_prayers_with_icons_and`
- EN: Always show full layout  
  BN: সবসময় পূর্ণ লেআউট দেখান  
  `widget_config_always_show_full_layout`
- EN: Islamic midnight  
  BN: ইসলামি মধ্যরাত  
  `widget_config_islamic_midnight`
- EN: 12-hour clock only  
  BN: শুধু ১২ ঘণ্টার ঘড়িতে  
  `widget_config_12_hour_clock_only`
- EN: am / pm  
  BN: এএম / পিএম  
  `widget_config_am_pm`
- EN: Icons  
  BN: আইকন  
  `widget_config_icons`
- EN: Countdown  
  BN: কাউন্টডাউন  
  `widget_config_countdown`
- EN: Show  
  BN: দেখান  
  `widget_config_show`
- EN: Font weight  
  BN: লেখার পুরুত্ব  
  `widget_config_font_weight`
- EN: Icon size  
  BN: আইকনের আকার  
  `widget_config_icon_size`
- EN: Text size  
  BN: লেখার আকার  
  `widget_config_text_size`
- EN: Text & icons  
  BN: লেখা ও আইকন  
  `widget_config_text_icons`
- EN: Box size  
  BN: বক্সের আকার  
  `widget_config_box_size`
- EN: Position in cell  
  BN: ঘরের ভেতরে অবস্থান  
  `widget_config_position_in_cell`
- EN: %1$s dp  
  BN: %1$s dp  
  `widget_config_dp`
- EN: Spacing between items  
  BN: আইটেমের মাঝের ফাঁক  
  `widget_config_spacing_between_items`
- EN: Horizontal padding (start/end)  
  BN: আনুভূমিক প্যাডিং (শুরু/শেষ)  
  `widget_config_horizontal_padding_start_end`
- EN: Vertical padding (top/bottom)  
  BN: উল্লম্ব প্যাডিং (ওপর/নিচ)  
  `widget_config_vertical_padding_top_bottom`
- EN: Corner radius  
  BN: কোণের বাঁক  
  `widget_config_corner_radius`
- EN: Layout  
  BN: লেআউট  
  `widget_config_layout`
- EN: Prayer times around ticks  
  BN: টিকের পাশে নামাজের সময়  
  `widget_config_prayer_times_around_ticks`
- EN: Wide  
  BN: চওড়া  
  `widget_config_wide`
- EN: Square  
  BN: বর্গাকার  
  `widget_config_square`
- EN: Preview height  
  BN: প্রিভিউর উচ্চতা  
  `widget_config_preview_height`
- EN: Preview width  
  BN: প্রিভিউর প্রস্থ  
  `widget_config_preview_width`
- EN: Use the launcher's handles to resize the actual widget. Preview dimensions simulate that allocation.  
  BN: আসল উইজেটের আকার বদলাতে লঞ্চারের হ্যান্ডেল ব্যবহার করুন। প্রিভিউর মাপ সেই জায়গাটি অনুকরণ করে।  
  `widget_config_use_the_launcher_s_handles`
- EN: Outer margin  
  BN: বাইরের মার্জিন  
  `widget_config_outer_margin`
- EN: Overall content scale  
  BN: সামগ্রিক কনটেন্টের মাপ  
  `widget_config_overall_content_scale`
- EN: Off: wrap content; the launcher still reserves its grid cells  
  BN: বন্ধ: কনটেন্ট অনুযায়ী মাপ; লঞ্চার তবুও গ্রিডের ঘরগুলো রেখে দেয়  
  `widget_config_off_wrap_content_the_launcher`
- EN: Fill the entire cell  
  BN: পুরো ঘর ভরে দিন  
  `widget_config_fill_the_entire_cell`
- EN: Coverage & size  
  BN: বিস্তার ও আকার  
  `widget_config_coverage_size`
- EN: Opacity  
  BN: অস্বচ্ছতা  
  `widget_config_opacity`
- EN: Accent  
  BN: প্রধান রং  
  `widget_config_accent`
- EN: Theme  
  BN: থিম  
  `widget_config_theme`
- EN: Times to show  
  BN: যে সময়গুলো দেখাবে  
  `widget_config_times_to_show`
- EN: Add custom counters in Streaks → Nafl → Customize worship.  
  BN: ধারাবাহিকতা → নফল → ইবাদতের তালিকা সাজান থেকে নিজস্ব কাউন্টার যোগ করুন।  
  `widget_config_add_custom_counters_in_streaks`
- EN: Tap to switch wallpaper  
  BN: ওয়ালপেপার বদলাতে ট্যাপ করুন  
  `widget_config_tap_to_switch_wallpaper`
- EN: Save  
  BN: সংরক্ষণ করুন  
  `widget_config_save`
- EN: Add widget  
  BN: উইজেট যোগ করুন  
  `widget_config_add_widget`
- EN: Widget preview  
  BN: উইজেট প্রিভিউ  
  `widget_config_widget_preview`
- EN: Open  
  BN: খুলুন  
  `widget_ui_open`
- EN: Select a counter  
  BN: কাউন্টার বাছুন  
  `widget_ui_select_a_counter`
- EN: Today · tap +1  
  BN: আজ · ট্যাপ +১  
  `widget_ui_today_tap_1`
- EN: tap +1  
  BN: ট্যাপ +১  
  `widget_ui_tap_1`
- EN: Target %1$s  
  BN: লক্ষ্য %1$s  
  `widget_ui_target`
- EN: day streak · best %1$s  
  BN: দিন টানা · সেরা %1$s  
  `widget_ui_day_streak_best`
- EN: in  
  BN: বাকি  
  `widget_ui_in`
- EN: %1$s<br>Iqamah %2$s  
  BN: %1$s<br>ইকামত %2$s  
  `widget_ui_iqamah`
- EN: Istighfar counter, 33 of 100, progress ring  
  BN: ইস্তিগফার কাউন্টার, ১০০-এর মধ্যে ৩৩, অগ্রগতির বৃত্ত  
  `widget_preview_tasbih_desc`

## qibla

- EN: Qibla  
  BN: কিবলা  
  `qibla_title`
- EN: Change location  
  BN: অবস্থান বদলান  
  `qibla_change_location`
- EN: How to find the Qibla  
  BN: কীভাবে কিবলা খুঁজবেন  
  `qibla_help`
- EN: Qibla is %1$d° from North  
  BN: কিবলা উত্তর দিক থেকে %1$d°  
  `qibla_from_north`
- EN: %1$d°  
  BN: %1$d°  
  `qibla_degrees`
- EN: turn right  
  BN: ডানে ঘুরুন  
  `qibla_turn_right`
- EN: turn left  
  BN: বামে ঘুরুন  
  `qibla_turn_left`
- EN: Turn right %1$d°  
  BN: ডানে %1$d° ঘুরুন  
  `qibla_turn_right_deg`
- EN: Turn left %1$d°  
  BN: বামে %1$d° ঘুরুন  
  `qibla_turn_left_deg`
- EN: You're facing the Qibla  
  BN: আপনি কিবলার দিকে মুখ করে আছেন  
  `qibla_aligned`
- EN: Turn your body slowly until the Kaaba icon sits under the ▲ pointer at the top.  
  BN: ধীরে ধীরে শরীর ঘোরান, যতক্ষণ না কাবার চিহ্নটি ওপরের ▲ নির্দেশকের নিচে আসে।  
  `qibla_turn_hint`
- EN: The Kaaba is under the top pointer. You can pray in this direction.  
  BN: কাবা ওপরের নির্দেশকের নিচে আছে। আপনি এই দিকে নামাজ পড়তে পারেন।  
  `qibla_aligned_hint`
- EN: Qibla %1$d° · %2$s km to Makkah  
  BN: কিবলা %1$d° · মক্কা %2$s কিমি দূরে  
  `qibla_summary`
- EN: from North  
  BN: উত্তর থেকে  
  `qibla_from_north_label`
- EN: %1$s km  
  BN: %1$s কিমি  
  `qibla_km`
- EN: to Makkah  
  BN: মক্কা পর্যন্ত  
  `qibla_to_makkah`
- EN: Accuracy %1$d%%  
  BN: নির্ভুলতা %1$d%%  
  `qibla_accuracy`
- EN: Light tick every 10° as you turn  
  BN: ঘোরার সময় প্রতি ১০°-তে হালকা কম্পন  
  `qibla_tick_hint`
- EN: Stronger vibration when aligned  
  BN: সঠিক দিকে এলে জোরালো কম্পন  
  `qibla_aligned_haptic`
- EN: Haptics are off  
  BN: কম্পন বন্ধ আছে  
  `qibla_haptics_off`
- EN: Works in any orientation  
  BN: যেভাবেই ধরুন, কাজ করে  
  `qibla_any_orientation`
- EN: Flat, upright, landscape, left or right hand.  
  BN: সমানভাবে, খাড়াভাবে, আড়াআড়ি, বাম বা ডান হাতে।  
  `qibla_any_orientation_body`
- EN: N  
  BN: উ  
  `qibla_north`
- EN: E  
  BN: পূ  
  `qibla_east`
- EN: S  
  BN: দ  
  `qibla_south`
- EN: W  
  BN: প  
  `qibla_west`
- EN: Starting compass…  
  BN: কম্পাস চালু হচ্ছে…  
  `qibla_waiting`
- EN: The compass sensor is not sending data. Close other compass apps, then reopen this tab, or restart the phone.  
  BN: কম্পাস সেন্সর থেকে তথ্য আসছে না। অন্য কম্পাস অ্যাপ বন্ধ করে এই ট্যাবটি আবার খুলুন, অথবা ফোন রিস্টার্ট করুন।  
  `qibla_no_data`
- EN: This phone has no magnetic sensor, so the direction can't be shown live.  
  BN: এই ফোনে চৌম্বক সেন্সর নেই, তাই দিক সরাসরি দেখানো যাচ্ছে না।  
  `qibla_no_sensor`
- EN: Use this bearing with any compass. The dial is drawn with north at the top.  
  BN: যেকোনো কম্পাসের সাথে এই কোণটি ব্যবহার করুন। ডায়ালের ওপরে উত্তর দিক ধরা হয়েছে।  
  `qibla_static_hint`
- EN: from North  
  BN: উত্তর থেকে  
  `qibla_static_center`
- EN: Calibration needed · tap to fix  
  BN: ক্যালিব্রেশন দরকার · ঠিক করতে ট্যাপ করুন  
  `qibla_calibrate_needed`
- EN: Magnetic interference nearby · tap to fix  
  BN: কাছে চৌম্বকীয় বাধা · ঠিক করতে ট্যাপ করুন  
  `qibla_interference`
- EN: Sensor: %1$s  
  BN: সেন্সর: %1$s  
  `qibla_sensor`
- EN: Geomagnetic rotation vector  
  BN: ভূচৌম্বকীয় রোটেশন ভেক্টর  
  `qibla_sensor_geomag`
- EN: Accelerometer + magnetometer  
  BN: অ্যাক্সিলোমিটার + ম্যাগনেটোমিটার  
  `qibla_sensor_accel`
- EN: Automatic location is on but location permission is off, so the Qibla uses your last saved place.  
  BN: স্বয়ংক্রিয় অবস্থান চালু আছে কিন্তু অবস্থানের অনুমতি বন্ধ, তাই কিবলা আপনার সর্বশেষ সংরক্ষিত স্থান ব্যবহার করছে।  
  `qibla_location_permission`
- EN: Allow location  
  BN: অবস্থানের অনুমতি দিন  
  `qibla_allow_location`
- EN: Hold your phone any way that feels natural.  
  BN: যেভাবে স্বাচ্ছন্দ্য বোধ করেন, সেভাবেই ফোন ধরুন।  
  `qibla_howto_sub`
- EN: Flat  
  BN: সমানভাবে  
  `qibla_pose_flat`
- EN: In your palm  
  BN: হাতের তালুতে  
  `qibla_pose_flat_sub`
- EN: Upright  
  BN: খাড়াভাবে  
  `qibla_pose_upright`
- EN: In front of you  
  BN: আপনার সামনে  
  `qibla_pose_upright_sub`
- EN: Landscape  
  BN: আড়াআড়ি  
  `qibla_pose_landscape`
- EN: Sideways  
  BN: পাশ করে  
  `qibla_pose_landscape_sub`
- EN: Either hand  
  BN: যেকোনো হাতে  
  `qibla_pose_hand`
- EN: Left or right  
  BN: বাম বা ডান  
  `qibla_pose_hand_sub`
- EN: Turn your body slowly, keeping the phone in front of you.  
  BN: ফোনটি সামনে রেখে ধীরে ধীরে শরীর ঘোরান।  
  `qibla_step1`
- EN: Stop when the Kaaba icon is under the ▲ pointer. You feel light ticks as you turn and a stronger vibration when aligned.  
  BN: কাবার চিহ্ন ▲ নির্দেশকের নিচে এলে থামুন। ঘোরার সময় হালকা কম্পন এবং সঠিক দিকে এলে জোরালো কম্পন অনুভব করবেন।  
  `qibla_step2`
- EN: Keep away from metal, magnets and magnetic cases.  
  BN: ধাতু, চুম্বক ও চুম্বকযুক্ত কেস থেকে দূরে থাকুন।  
  `qibla_step3`
- EN: Haptics follow the app's vibration setting. Turn that off to silence them here too.  
  BN: কম্পন অ্যাপের ভাইব্রেশন সেটিং অনুসরণ করে। সেটি বন্ধ করলে এখানেও বন্ধ থাকবে।  
  `qibla_step4`
- EN: Haptics (shared with Tasbih and Qada)  
  BN: কম্পন (তাসবিহ ও কাযার সাথে একই)  
  `qibla_haptics_toggle`
- EN: Got it  
  BN: বুঝেছি  
  `qibla_got_it`
- EN: Calibrate the compass  
  BN: কম্পাস ক্যালিব্রেট করুন  
  `qibla_calibrate_title`
- EN: The compass needs a quick reset to be accurate.  
  BN: নির্ভুল হওয়ার জন্য কম্পাসটি একবার রিসেট করা দরকার।  
  `qibla_calibrate_sub`
- EN: Metal or a magnet nearby is pulling the compass off course.  
  BN: কাছের কোনো ধাতু বা চুম্বক কম্পাসকে ভুল দিকে টানছে।  
  `qibla_interference_sub`
- EN: Compass accuracy  
  BN: কম্পাসের নির্ভুলতা  
  `qibla_compass_accuracy`
- EN: Low  
  BN: কম  
  `qibla_q_low`
- EN: Fair  
  BN: মোটামুটি  
  `qibla_q_fair`
- EN: Good  
  BN: ভালো  
  `qibla_q_good`
- EN: Interference  
  BN: বাধা  
  `qibla_q_interference`
- EN: Move the phone in a figure-8 a few times.  
  BN: ফোনটি কয়েকবার ইংরেজি 8-এর মতো করে ঘোরান।  
  `qibla_cal1`
- EN: Step away from metal, electronics and magnetic cases.  
  BN: ধাতু, ইলেকট্রনিক যন্ত্র ও চুম্বকযুক্ত কেস থেকে সরে যান।  
  `qibla_cal2`
- EN: Magnetic field: %1$d µT (normal is about 25–65)  
  BN: চৌম্বক ক্ষেত্র: %1$d µT (স্বাভাবিক প্রায় ২৫–৬৫)  
  `qibla_field`
- EN: Rotation vector (gyro + magnetometer)  
  BN: রোটেশন ভেক্টর (জাইরো + ম্যাগনেটোমিটার)  
  `qibla_sensor_rotation_vector_gyro_magnetometer`
- EN: Compass not reliable  
  BN: কম্পাস নির্ভরযোগ্য নয়  
  `qibla_unreliable`
- EN: The direction shown may be wrong. Fix the compass before you use it to pray.  
  BN: দেখানো দিকটি ভুল হতে পারে। নামাজের জন্য ব্যবহারের আগে কম্পাস ঠিক করে নিন।  
  `qibla_unreliable_hint`
- EN: Fix compass  
  BN: কম্পাস ঠিক করুন  
  `qibla_fix_now`
- EN: On a foldable phone, calibrate again after folding or unfolding it.  
  BN: ফোল্ড ফোনে ভাঁজ বা খোলার পর আবার ক্যালিব্রেট করুন।  
  `qibla_cal3`
- EN: Compass diagnostics  
  BN: কম্পাস ডায়াগনস্টিকস  
  `qibla_diag_title`
- EN: Azimuths are measured from magnetic north. The shown heading adds declination.  
  BN: অ্যাজিমুথ চৌম্বকীয় উত্তর থেকে মাপা। দেখানো দিকে চৌম্বক বিচ্যুতি যোগ করা হয়।  
  `qibla_diag_note`
- EN: Sensor  
  BN: সেন্সর  
  `qibla_diag_sensor`
- EN: Source  
  BN: উৎস  
  `qibla_diag_source`
- EN: Magnetic azimuth (accel + magnetometer)  
  BN: চৌম্বক অ্যাজিমুথ (অ্যাক্সিলোমিটার + ম্যাগনেটোমিটার)  
  `qibla_diag_magnetic`
- EN: Rotation vector azimuth  
  BN: রোটেশন ভেক্টর অ্যাজিমুথ  
  `qibla_diag_rv`
- EN: Difference between them  
  BN: দুটির পার্থক্য  
  `qibla_diag_drift`
- EN: Shown heading (true north)  
  BN: দেখানো দিক (প্রকৃত উত্তর)  
  `qibla_diag_shown`
- EN: Declination  
  BN: চৌম্বক বিচ্যুতি  
  `qibla_diag_decl`
- EN: Field strength  
  BN: চৌম্বক ক্ষেত্রের মান  
  `qibla_diag_field`
- EN: Magnetometer accuracy  
  BN: ম্যাগনেটোমিটারের নির্ভুলতা  
  `qibla_diag_mag_acc`
- EN: Rotation vector accuracy  
  BN: রোটেশন ভেক্টরের নির্ভুলতা  
  `qibla_diag_rv_acc`
- EN: Estimated heading error  
  BN: দিকের আনুমানিক ত্রুটি  
  `qibla_diag_err`
- EN: Pitch  
  BN: সামনে-পেছনে হেলানো  
  `qibla_diag_pitch`
- EN: Roll  
  BN: ডানে-বামে হেলানো  
  `qibla_diag_roll`
- EN: Display rotation  
  BN: ডিসপ্লের ঘূর্ণন  
  `qibla_diag_rotation`
- EN: Screen  
  BN: স্ক্রিন  
  `qibla_diag_screen`
- EN: Fold posture  
  BN: ফোল্ডের অবস্থা  
  `qibla_diag_fold`
- EN: Status  
  BN: অবস্থা  
  `qibla_diag_status`
- EN: —  
  BN: —  
  `qibla_diag_none`
- EN: %1$s°  
  BN: %1$s°  
  `qibla_diag_deg`
- EN: %1$s µT  
  BN: %1$s µT  
  `qibla_diag_ut`
- EN: %1$s × %2$s dp · #%3$s  
  BN: %1$s × %2$s dp · #%3$s  
  `qibla_diag_screen_value`
- EN: %1$s · type %2$s  
  BN: %1$s · ধরন %2$s  
  `qibla_diag_sensor_value`
- EN: Unreliable  
  BN: নির্ভরযোগ্য নয়  
  `qibla_acc_unreliable`
- EN: Low  
  BN: কম  
  `qibla_acc_low`
- EN: Medium  
  BN: মাঝারি  
  `qibla_acc_medium`
- EN: High  
  BN: ভালো  
  `qibla_acc_high`
- EN: Folded  
  BN: ভাঁজ করা  
  `qibla_fold_closed`
- EN: Half open  
  BN: আধখোলা  
  `qibla_fold_half`
- EN: Unfolded  
  BN: খোলা  
  `qibla_fold_open`
- EN: Not reported  
  BN: জানা যায়নি  
  `qibla_fold_unknown`
- EN: %1$s (%2$s°)  
  BN: %1$s (%2$s°)  
  `qibla_fold_value`
- EN: Copy  
  BN: কপি করুন  
  `qibla_diag_copy`

## summary

- EN: Your day  
  BN: আপনার দিন  
  `summary_your_day`
- EN: Your week  
  BN: আপনার সপ্তাহ  
  `summary_your_week`
- EN: %1$s · so far  
  BN: %1$s · এখন পর্যন্ত  
  `summary_so_far`
- EN: %1$s fard · %2$s Sunnah rakaat · %3$s other nafl · %4$s other worship · %5$s dhikr · %6$s Quran pages (%7$s days) · %8$s Qada recovered  
  BN: %1$s ফরজ · %2$s রাকাত সুন্নত · %3$s অন্যান্য নফল · %4$s অন্যান্য ইবাদত · %5$s যিকির · %6$s পৃষ্ঠা কুরআন (%7$s দিন) · %8$s কাযা আদায়  
  `summary_body`
- EN: View summary  
  BN: সারাংশ দেখুন  
  `summary_view`
- EN: Daily & weekly summaries  
  BN: দৈনিক ও সাপ্তাহিক সারাংশ  
  `summary_channel`
- EN: Optional private reflections on recorded worship  
  BN: সংরক্ষিত ইবাদতের ওপর ঐচ্ছিক ব্যক্তিগত পর্যালোচনা  
  `summary_channel_desc`
- EN: Could not record summary delivery  
  BN: সারাংশ পাঠানোর তথ্য লেখা যায়নি  
  `summary_notifications_could_not_record_summary_d`

## prayer

- EN: Fajr  
  BN: ফজর  
  `prayer_fajr`
- EN: Sunrise  
  BN: সূর্যোদয়  
  `prayer_sunrise`
- EN: Dhuhr  
  BN: যোহর  
  `prayer_dhuhr`
- EN: Asr  
  BN: আসর  
  `prayer_asr`
- EN: Maghrib  
  BN: মাগরিব  
  `prayer_maghrib`
- EN: Isha  
  BN: এশা  
  `prayer_isha`
- EN: Witr  
  BN: বিতর  
  `prayer_witr`
- EN: FJR  
  BN: ফজর  
  `prayer_abbr_fajr`
- EN: SUN  
  BN: উদয়  
  `prayer_abbr_sunrise`
- EN: DHR  
  BN: যোহর  
  `prayer_abbr_dhuhr`
- EN: ASR  
  BN: আসর  
  `prayer_abbr_asr`
- EN: MGB  
  BN: মাগ.  
  `prayer_abbr_maghrib`
- EN: ISH  
  BN: এশা  
  `prayer_abbr_isha`
- EN: Jumu'ah  
  BN: জুমআ  
  `prayer_jumuah`
- EN: WTR  
  BN: বিতর  
  `prayer_abbr_witr`
- EN: Close  
  BN: বন্ধ করুন  
  `prayer_settings_close`
- EN: Last crash  
  BN: সর্বশেষ ক্র্যাশ  
  `prayer_settings_last_crash`
- EN: Clear diagnostics  
  BN: ডায়াগনস্টিকস মুছুন  
  `prayer_settings_clear_diagnostics`
- EN: Diagnostics copied  
  BN: ডায়াগনস্টিকস কপি হয়েছে  
  `prayer_settings_diagnostics_copied`
- EN: Copies the crash and error log (no location or personal data) to share with the developer  
  BN: ডেভেলপারকে পাঠাতে ক্র্যাশ ও ত্রুটির লগ কপি করে (কোনো অবস্থান বা ব্যক্তিগত তথ্য নেই)  
  `prayer_settings_copies_the_crash_and_error`
- EN: Copy diagnostics  
  BN: ডায়াগনস্টিকস কপি করুন  
  `prayer_settings_copy_diagnostics`
- EN: No crashes recorded  
  BN: কোনো ক্র্যাশ রেকর্ড হয়নি  
  `prayer_settings_no_crashes_recorded`
- EN: Last crash report  
  BN: সর্বশেষ ক্র্যাশ রিপোর্ট  
  `prayer_settings_last_crash_report`
- EN: Diagnostics  
  BN: ডায়াগনস্টিকস  
  `prayer_settings_diagnostics`
- EN: Calculation, location, notification and sound settings go back to defaults (Sharjah, Authority of Dubai).  
  BN: হিসাব পদ্ধতি, অবস্থান, নোটিফিকেশন ও শব্দের সেটিংস ডিফল্টে ফিরে যাবে (শারজাহ, দুবাই কর্তৃপক্ষ)।  
  `prayer_settings_calculation_location_notificatio`
- EN: Reset all settings?  
  BN: সব সেটিংস রিসেট করবেন?  
  `prayer_settings_reset_all_settings`
- EN: Prayer log and widgets are kept  
  BN: নামাজের রেকর্ড ও উইজেট থেকে যাবে  
  `prayer_settings_prayer_log_and_widgets_are`
- EN: Reset all settings  
  BN: সব সেটিংস রিসেট করুন  
  `prayer_settings_reset_all_settings_2`
- EN: Show onboarding again  
  BN: প্রাথমিক সেটআপ আবার দেখান  
  `prayer_settings_show_onboarding_again`
- EN: Manage  
  BN: ব্যবস্থাপনা  
  `prayer_settings_manage`
- EN: No accounts, no analytics. Location stays on the device and is only used to calculate times.  
  BN: কোনো অ্যাকাউন্ট নেই, কোনো অ্যানালিটিক্স নেই। অবস্থান ডিভাইসেই থাকে এবং শুধু সময় হিসাবের জন্য ব্যবহৃত হয়।  
  `prayer_settings_no_accounts_no_analytics_locatio`
- EN: Privacy  
  BN: গোপনীয়তা  
  `prayer_settings_privacy`
- EN: World cities from GeoNames (geonames.org), licensed CC BY 4.0. Bundled offline.  
  BN: বিশ্বের শহরের তথ্য GeoNames (geonames.org) থেকে, CC BY 4.0 লাইসেন্সে। অফলাইনে অন্তর্ভুক্ত।  
  `prayer_settings_world_cities_from_geonames_geona`
- EN: City database  
  BN: শহরের ডেটাবেস  
  `prayer_settings_city_database`
- EN: "Beautiful adhan.ogg" by Adam-synagda and "Adhan.ogg" by Aishatu98, Wikimedia Commons, CC0 (public domain)  
  BN: Adam-synagda-এর "Beautiful adhan.ogg" এবং Aishatu98-এর "Adhan.ogg", উইকিমিডিয়া কমন্স, CC0 (পাবলিক ডোমেইন)  
  `prayer_settings_beautiful_adhan_ogg_by_adam`
- EN: Adhan recordings  
  BN: আযানের রেকর্ডিং  
  `prayer_settings_adhan_recordings`
- EN: Version %1$s · offline prayer times, adhan, widgets and tracker  
  BN: সংস্করণ %1$s · অফলাইন নামাজের সময়, আযান, উইজেট ও ট্র্যাকার  
  `prayer_settings_version_offline_prayer_times_adh`
- EN: Prayer App  
  BN: Prayer App  
  `prayer_settings_prayer_app`
- EN: About  
  BN: পরিচিতি  
  `prayer_settings_about`
- EN: App  
  BN: অ্যাপ  
  `prayer_settings_app`
- EN: Iqamah  
  BN: ইকামত  
  `prayer_settings_iqamah`
- EN: Notifications are not allowed; the iqamah reminder remains off.  
  BN: নোটিফিকেশনের অনুমতি নেই; ইকামতের রিমাইন্ডার বন্ধ থাকবে।  
  `prayer_settings_notifications_are_not_allowed_th`
- EN: Shows time elapsed since the current prayer began, for this many minutes.  
  BN: বর্তমান নামাজ শুরুর পর কত সময় পেরিয়েছে তা এত মিনিট পর্যন্ত দেখায়।  
  `prayer_settings_shows_time_elapsed_since_the`
- EN: Count-up  
  BN: অতিবাহিত সময়  
  `prayer_settings_count_up`
- EN: After a prayer starts  
  BN: নামাজের ওয়াক্ত শুরুর পরে  
  `prayer_settings_after_a_prayer_starts`
- EN: The Islamic day starts at sunset  
  BN: ইসলামি দিন সূর্যাস্তে শুরু হয়  
  `prayer_settings_the_islamic_day_starts_at`
- EN: Advance after Maghrib  
  BN: মাগরিবের পর পরের দিন ধরুন  
  `prayer_settings_advance_after_maghrib`
- EN: %1$s day  
  BN: %1$s দিন  
  `prayer_settings_day`
- EN: +%1$s day  
  BN: +%1$s দিন  
  `prayer_settings_day_2`
- EN: Adjustment  
  BN: সমন্বয়  
  `prayer_settings_adjustment`
- EN: Hijri date  
  BN: হিজরি তারিখ  
  `prayer_settings_hijri_date`
- EN: FJR, DHR, ASR, MGB, ISH  
  BN: জায়গা কম হলে ছোট নাম দেখাবে, যেমন মাগরিব → মাগ.  
  `prayer_settings_fjr_dhr_asr_mgb_ish`
- EN: Abbreviated prayer names  
  BN: নামাজের সংক্ষিপ্ত নাম  
  `prayer_settings_abbreviated_prayer_names`
- EN: 24-hour clock  
  BN: ২৪ ঘণ্টার ঘড়ি  
  `prayer_settings_24_hour_clock`
- EN: Format  
  BN: ফরম্যাট  
  `prayer_settings_format`
- EN: Time  
  BN: সময়  
  `prayer_settings_time`
- EN: Enter coordinates  
  BN: স্থানাঙ্ক দিন  
  `prayer_settings_enter_coordinates`
- EN: Choose a city  
  BN: একটি শহর বেছে নিন  
  `prayer_settings_choose_a_city`
- EN: Times are only recalculated when you move further than this.  
  BN: এর চেয়ে বেশি দূরে গেলেই কেবল সময় আবার হিসাব করা হয়।  
  `prayer_settings_times_are_only_recalculated_when`
- EN: Geofence  
  BN: জিওফেন্স  
  `prayer_settings_geofence`
- EN: Update now  
  BN: এখনই হালনাগাদ করুন  
  `prayer_settings_update_now`
- EN: Uses network/GPS occasionally, low power  
  BN: মাঝে মাঝে নেটওয়ার্ক/জিপিএস ব্যবহার করে, কম ব্যাটারি খরচ  
  `prayer_settings_uses_network_gps_occasionally_lo`
- EN: Automatic location  
  BN: স্বয়ংক্রিয় অবস্থান  
  `prayer_settings_automatic_location`
- EN: Current  
  BN: বর্তমান  
  `prayer_settings_current`
- EN: Location  
  BN: অবস্থান  
  `prayer_settings_location`
- EN: Location permission denied – choose a city instead  
  BN: অবস্থানের অনুমতি দেওয়া হয়নি – এর বদলে একটি শহর বেছে নিন  
  `prayer_settings_location_permission_denied_choos`
- EN: High latitude rule  
  BN: উচ্চ অক্ষাংশের নিয়ম  
  `prayer_settings_high_latitude_rule`
- EN: Fajr %1$s°, Isha %2$s°  
  BN: ফজর %1$s°, এশা %2$s°  
  `prayer_settings_fajr_isha`
- EN: Fajr %1$s°, Isha +%2$s min  
  BN: ফজর %1$s°, এশা +%2$s মিনিট  
  `prayer_settings_fajr_isha_min`
- EN: Method  
  BN: পদ্ধতি  
  `prayer_settings_method`
- EN: Today with these settings  
  BN: এই সেটিংসে আজ  
  `prayer_settings_today_with_these_settings`
- EN: Calculation  
  BN: হিসাব পদ্ধতি  
  `prayer_settings_calculation`
- EN: Invalid settings  
  BN: অবৈধ সেটিংস  
  `prayer_settings_invalid_settings`

## status

- EN: On time  
  BN: সময়মতো  
  `status_on_time`
- EN: Late  
  BN: দেরিতে  
  `status_late`
- EN: Missed  
  BN: ছুটে গেছে  
  `status_missed`
- EN: Clear  
  BN: মুছুন  
  `status_clear`
- EN: Not marked  
  BN: চিহ্নিত নয়  
  `status_not_marked`
- EN: Not due yet  
  BN: এখনো সময় হয়নি  
  `status_upcoming`
- EN: missed  
  BN: ছুটে গেছে  
  `status_missed_lower`

## fmt

- EN: %1$d%%  
  BN: %1$d%%  
  `fmt_percent`
- EN: %1$s / %2$s  
  BN: %1$s / %2$s  
  `fmt_of`
- EN: %1$s/%2$s  
  BN: %1$s/%2$s  
  `fmt_of_short`
- EN: %1$s: %2$s  
  BN: %1$s: %2$s  
  `fmt_pair`
- EN: —  
  BN: —  
  `fmt_dash`
- EN: +%1$s  
  BN: +%1$s  
  `fmt_plus`
- EN: −%1$s  
  BN: −%1$s  
  `fmt_minus`
- EN: %1$sK  
  BN: %1$s হাজার  
  `fmt_k`
- EN: %1$sM  
  BN: %1$s মিলিয়ন  
  `fmt_m`
- EN: %1$sB  
  BN: %1$s বিলিয়ন  
  `fmt_b`
- EN: %1$s – %2$s  
  BN: %1$s – %2$s  
  `fmt_range`
- EN: %1$s · %2$s  
  BN: %1$s · %2$s  
  `fmt_dot`
- EN: %1$s %2$s  
  BN: %1$s %2$s  
  `fmt_sentences`
- EN: .  
  BN: ।  
  `fmt_tip_join`
- EN: /%1$s  
  BN: /%1$s  
  `fmt_slash_of`
- EN: / %1$s  
  BN: / %1$s  
  `fmt_out_of`
- EN: %1$s lakh  
  BN: %1$s লাখ  
  `fmt_lakh`
- EN: %1$s crore  
  BN: %1$s কোটি  
  `fmt_crore`

## date

- EN: EEE, d MMM  
  BN: EEE, d MMM  
  `date_day`
- EN: EEEE, d MMM yyyy  
  BN: EEEE, d MMM yyyy  
  `date_day_full`
- EN: EEE d MMM yyyy  
  BN: EEE d MMM yyyy  
  `date_day_long`
- EN: d MMM  
  BN: d MMM  
  `date_short`
- EN: d MMM yyyy  
  BN: d MMM yyyy  
  `date_short_year`
- EN: MMMM yyyy  
  BN: MMMM yyyy  
  `date_month`
- EN: MMM yyyy  
  BN: MMM yyyy  
  `date_month_short`
- EN: yyyy  
  BN: yyyy  
  `date_year`

## streaks

- EN: Streaks  
  BN: ধারাবাহিকতা  
  `streaks_title`
- EN: 🔥 %1$s day streak · %2$s prayers in a row  
  BN: 🔥 %1$s দিন টানা · পরপর %2$sটি নামাজ  
  `streaks_day_streak_prayers_in_a`
- EN: not marked  
  BN: চিহ্নিত নয়  
  `streaks_not_marked`
- EN: prayed late  
  BN: দেরিতে আদায়  
  `streaks_prayed_late`
- EN: prayed on time  
  BN: সময়মতো আদায়  
  `streaks_prayed_on_time`
- EN: Could not load your prayer tracker  
  BN: আপনার নামাজ ট্র্যাকার লোড করা যায়নি  
  `streaks_could_not_load_your_prayer`

## history

- EN: Today  
  BN: আজ  
  `history_today`
- EN: Yesterday  
  BN: গতকাল  
  `history_yesterday`
- EN: Previous period  
  BN: আগের সময়কাল  
  `history_prev`
- EN: Next period  
  BN: পরের সময়কাল  
  `history_next`
- EN: Back to today  
  BN: আজকের দিনে ফিরে যান  
  `history_back_today`
- EN: vs %1$s  
  BN: তুলনা: %1$s  
  `history_vs`
- EN: yesterday  
  BN: গতকাল  
  `history_vs_yesterday`
- EN: the day before  
  BN: আগের দিন  
  `history_vs_prev_day`
- EN: last week  
  BN: গত সপ্তাহ  
  `history_vs_last_week`
- EN: the week before  
  BN: আগের সপ্তাহ  
  `history_vs_prev_week`
- EN: %1$s (same days)  
  BN: %1$s (একই দিনগুলো)  
  `history_same_days`
- EN: Loading your history…  
  BN: আপনার ইতিহাস লোড হচ্ছে…  
  `history_loading`
- EN: Could not load your history. Your saved logs are unchanged.  
  BN: আপনার ইতিহাস লোড করা যায়নি। সংরক্ষিত তথ্য অপরিবর্তিত আছে।  
  `history_error`
- EN: Only saved worship is shown. Each kind keeps its own unit, and there is no overall score.  
  BN: শুধু সংরক্ষিত ইবাদত দেখানো হয়। প্রতিটি ধরনের নিজস্ব একক আছে, কোনো সামগ্রিক স্কোর নেই।  
  `history_note`

## kpi

- EN: Fard  
  BN: ফরজ  
  `kpi_fard`
- EN: Sunnah  
  BN: সুন্নত  
  `kpi_sunnah`
- EN: Dhikr  
  BN: যিকির  
  `kpi_dhikr`
- EN: Quran  
  BN: কুরআন  
  `kpi_quran`
- EN: Qada  
  BN: কাযা  
  `kpi_qada`
- EN: Streak  
  BN: ধারাবাহিকতা  
  `kpi_streak`
- EN: Best %1$d  
  BN: সেরা %1$d  
  `kpi_best`

## sec

- EN: Fard prayers  
  BN: ফরজ নামাজ  
  `sec_fard`
- EN: Sunnah & nafl  
  BN: সুন্নত ও নফল  
  `sec_sunnah`
- EN: Tasbih & dhikr  
  BN: তাসবিহ ও যিকির  
  `sec_dhikr`
- EN: Quran  
  BN: কুরআন  
  `sec_quran`
- EN: Qada  
  BN: কাযা  
  `sec_qada`
- EN: Reminders  
  BN: রিমাইন্ডার  
  `sec_reminders`

## label

- EN: prayed  
  BN: আদায়  
  `label_prayed`
- EN: %1$s on time  
  BN: %1$s সময়মতো  
  `label_on_time_n`
- EN: %1$s late  
  BN: %1$s দেরিতে  
  `label_late_n`
- EN: %1$s missed  
  BN: %1$s ছুটেছে  
  `label_missed_n`
- EN: on time  
  BN: সময়মতো  
  `label_on_time`
- EN: Done  
  BN: সম্পন্ন  
  `label_done`

## sub

- EN: CALENDAR · TAP A DAY TO EDIT  
  BN: ক্যালেন্ডার · সম্পাদনা করতে দিনে ট্যাপ করুন  
  `sub_calendar`
- EN: YEAR AT A GLANCE  
  BN: এক নজরে বছর  
  `sub_year`
- EN: BY PRAYER  
  BN: নামাজ অনুযায়ী  
  `sub_by_prayer`
- EN: DAILY SUNNAH  
  BN: দৈনিক সুন্নত  
  `sub_sunnah`
- EN: OTHER NAFL & WORSHIP · %1$s  
  BN: অন্যান্য নফল ও ইবাদত · %1$s  
  `sub_other`
- EN: ALL COUNTERS  
  BN: সব কাউন্টার  
  `sub_counters`
- EN: LAST 7 DAYS  
  BN: গত ৭ দিন  
  `sub_last7`
- EN: ON TIME BY WEEKDAY (%)  
  BN: বার অনুযায়ী সময়মতো (%)  
  `sub_weekday`
- EN: RELATED  
  BN: সম্পর্কিত  
  `sub_related`
- EN: DAILY HISTORY  
  BN: দৈনিক ইতিহাস  
  `sub_daily`

## streak

- EN: Current streak  
  BN: বর্তমান ধারাবাহিকতা  
  `streak_current`
- EN: Best streak  
  BN: সেরা ধারাবাহিকতা  
  `streak_best`
- EN: Prayers in a row  
  BN: টানা নামাজ  
  `streak_in_row`
- EN: Days with all 5  
  BN: পাঁচ ওয়াক্ত পূর্ণ দিন  
  `streak_full`
- EN: Streak history  
  BN: ধারাবাহিকতার ইতিহাস  
  `streak_history`
- EN: Hide streak history  
  BN: ধারাবাহিকতার ইতিহাস লুকান  
  `streak_history_hide`
- EN: No full days yet. A streak day has all five prayers.  
  BN: এখনো কোনো পূর্ণ দিন নেই। পাঁচ ওয়াক্ত নামাজ হলে একটি ধারাবাহিক দিন গণনা হয়।  
  `streak_none`
- EN: %1$s · %2$s  
  BN: %1$s · %2$s  
  `streak_run`
- EN: Showing the latest %1$d of %2$d  
  BN: %2$dটির মধ্যে সর্বশেষ %1$dটি দেখানো হচ্ছে  
  `streak_more`

## quran

- EN: minutes reading  
  BN: মিনিট তিলাওয়াত  
  `quran_minutes`
- EN: reading mark  
  BN: তিলাওয়াতের চিহ্ন  
  `quran_mark`
- EN: days read  
  BN: দিন তিলাওয়াত  
  `quran_days`
- EN: Longest reading run: %1$s  
  BN: টানা সবচেয়ে বেশি তিলাওয়াত: %1$s  
  `quran_run`
- EN: Quran reminders  
  BN: কুরআন রিমাইন্ডার  
  `quran_reminders`
- EN: Quran details  
  BN: কুরআনের বিস্তারিত  
  `quran_detail`
- EN: Quran reminders (alarm sound)  
  BN: কুরআন রিমাইন্ডার (অ্যালার্মের শব্দ)  
  `quran_reminders_quran_reminders_alarm_sound`
- EN: Quran reading reminders  
  BN: কুরআন তিলাওয়াতের রিমাইন্ডার  
  `quran_reminders_quran_reading_reminders`
- EN: Take a moment to read, then log it in Streaks → Nafl.  
  BN: একটু সময় নিয়ে তিলাওয়াত করুন, তারপর ধারাবাহিকতা → নফল-এ লিখে রাখুন।  
  `quran_reminders_take_a_moment_to_read`
- EN: Time to read Quran  
  BN: কুরআন তিলাওয়াতের সময় হয়েছে  
  `quran_reminders_time_to_read_quran`
- EN: Could not schedule a Quran reminder. Check notification and alarm permissions.  
  BN: কুরআন রিমাইন্ডার নির্ধারণ করা যায়নি। নোটিফিকেশন ও অ্যালার্মের অনুমতি দেখুন।  
  `quran_reminders_could_not_schedule_a_quran`

## qada

- EN: made up  
  BN: আদায় হয়েছে  
  `qada_made_up`
- EN: %1$s left overall  
  BN: মোট %1$s বাকি  
  `qada_left`
- EN: %1$s left overall · done by %2$s at this pace  
  BN: মোট %1$s বাকি · এই গতিতে শেষ হবে %2$s  
  `qada_left_finish`
- EN: No qada debt set up yet.  
  BN: এখনো কোনো কাযা বকেয়া নির্ধারণ করা হয়নি।  
  `qada_none_set`
- EN: Counted separately from fard prayers.  
  BN: ফরজ নামাজ থেকে আলাদাভাবে গণনা করা হয়।  
  `qada_separate`
- EN: Qada details  
  BN: কাযার বিস্তারিত  
  `qada_detail`
- EN: Daily goal: %1$d  
  BN: দৈনিক লক্ষ্য: %1$d  
  `qada_goal`
- EN: See charts in History  
  BN: ইতিহাসে চার্ট দেখুন  
  `qada_see_history`
- EN: Reminder %1$s  
  BN: রিমাইন্ডার %1$s  
  `qada_reminder_at`
- EN: At %1$s if the goal isn't met  
  BN: লক্ষ্য পূরণ না হলে %1$s-এ  
  `qada_reminder_desc`
- EN: %1$s prayers made up of %2$s  
  BN: %2$s-এর মধ্যে %1$sটি নামাজ আদায় হয়েছে  
  `qada_made_up_of`
- EN: %1$d more make-up prayer to reach today's goal of %2$d.  
  BN: আজকের %2$d-এর লক্ষ্যে পৌঁছাতে আরও %1$dটি কাযা নামাজ বাকি।  
  `qada_goal_left.one`
- EN: %1$d more make-up prayers to reach today's goal of %2$d.  
  BN: আজকের %2$d-এর লক্ষ্যে পৌঁছাতে আরও %1$dটি কাযা নামাজ বাকি।  
  `qada_goal_left.other`
- EN: Qada goal  
  BN: কাযার লক্ষ্য  
  `qada_reminder_worker_qada_goal`
- EN: count out of range  
  BN: সংখ্যাটি সীমার বাইরে  
  `qada_count_out_of_range`
- EN: Future days cannot be edited  
  BN: ভবিষ্যতের দিন সম্পাদনা করা যায় না  
  `qada_future_days_cannot_be_edited`
- EN: %1$s yr  
  BN: %1$s বছর  
  `qada_yr`
- EN: Include Witr  
  BN: বিতর অন্তর্ভুক্ত করুন  
  `qada_include_witr`
- EN: 2 · Prayers owed  
  BN: ২ · বকেয়া নামাজ  
  `qada_2_prayers_owed`
- EN: Fill counts  
  BN: সংখ্যা বসিয়ে দিন  
  `qada_fill_counts`
- EN: Enter a period to calculate.  
  BN: হিসাব করতে একটি সময়কাল দিন।  
  `qada_enter_a_period_to_calculate`
- EN: %1$s days ≈ %2$s → %3$s of each prayer  
  BN: %1$s দিন ≈ %2$s → প্রতিটি নামাজ %3$sটি  
  `qada_days_of_each_prayer`
- EN: Days to exclude per month (e.g. menstruation)  
  BN: প্রতি মাসে বাদ দেওয়ার দিন (যেমন ঋতুস্রাব)  
  `qada_days_to_exclude_per_month`
- EN: To (YYYY-MM-DD)  
  BN: শেষ তারিখ (YYYY-MM-DD)  
  `qada_to_yyyy_mm_dd`
- EN: From (YYYY-MM-DD)  
  BN: শুরুর তারিখ (YYYY-MM-DD)  
  `qada_from_yyyy_mm_dd`
- EN: Months  
  BN: মাস  
  `qada_months`
- EN: Years  
  BN: বছর  
  `qada_years`
- EN: Date range  
  BN: তারিখের পরিসর  
  `qada_date_range`
- EN: Years & months  
  BN: বছর ও মাস  
  `qada_years_months`
- EN: Fills in the counts below. You can still edit them.  
  BN: নিচের সংখ্যাগুলো বসিয়ে দেয়। পরেও সম্পাদনা করতে পারবেন।  
  `qada_fills_in_the_counts_below`
- EN: 1 · Calculate (optional)  
  BN: ১ · হিসাব করুন (ঐচ্ছিক)  
  `qada_1_calculate_optional`
- EN: Qada lets you track prayers you are making up from the past. Work out how many you owe, then log each one as you pray it.  
  BN: কাযা দিয়ে অতীতের ছুটে যাওয়া নামাজ আদায়ের হিসাব রাখতে পারবেন। কতগুলো বকেয়া আছে হিসাব করুন, তারপর প্রতিটি আদায়ের সাথে সাথে লিখে রাখুন।  
  `qada_qada_lets_you_track_prayers`
- EN: Make up missed prayers  
  BN: ছুটে যাওয়া নামাজ কাযা করুন  
  `qada_make_up_missed_prayers`
- EN: Enter %1$s–%2$s  
  BN: %1$s–%2$s-এর মধ্যে দিন  
  `qada_enter`
- EN: Hour of day (0–23)  
  BN: দিনের ঘণ্টা (০–২৩)  
  `qada_hour_of_day_0_23`
- EN: Reminder hour  
  BN: রিমাইন্ডারের ঘণ্টা  
  `qada_reminder_hour`
- EN: Reset…  
  BN: রিসেট…  
  `qada_reset`
- EN: Edit debt  
  BN: বকেয়া সম্পাদনা  
  `qada_edit_debt`
- EN: Shared with the Tasbih counter's tap haptics  
  BN: তাসবিহ কাউন্টারের ট্যাপ কম্পনের সাথে যুক্ত  
  `qada_shared_with_the_tasbih_counter`
- EN: Tap vibration  
  BN: ট্যাপে কম্পন  
  `qada_tap_vibration`
- EN: Set a daily goal first  
  BN: আগে একটি দৈনিক লক্ষ্য দিন  
  `qada_set_a_daily_goal_first`
- EN: Daily reminder  
  BN: দৈনিক রিমাইন্ডার  
  `qada_daily_reminder`
- EN: Daily goal  
  BN: দৈনিক লক্ষ্য  
  `qada_daily_goal`
- EN: Expand settings  
  BN: সেটিংস খুলুন  
  `qada_expand_settings`
- EN: Collapse settings  
  BN: সেটিংস গুটিয়ে নিন  
  `qada_collapse_settings`
- EN: Vibration off  
  BN: কম্পন বন্ধ  
  `qada_vibration_off`
- EN: Vibration on  
  BN: কম্পন চালু  
  `qada_vibration_on`
- EN: Reminder off  
  BN: রিমাইন্ডার বন্ধ  
  `qada_reminder_off`
- EN: Goal %1$s/day  
  BN: লক্ষ্য দিনে %1$s  
  `qada_goal_day`
- EN: No daily goal  
  BN: দৈনিক লক্ষ্য নেই  
  `qada_no_daily_goal`
- EN: Goal, reminder & debt  
  BN: লক্ষ্য, রিমাইন্ডার ও বকেয়া  
  `qada_goal_reminder_debt`
- EN: Made up so far ≈ %1$s of prayers (5 prayers = 1 day)  
  BN: এখন পর্যন্ত আদায় ≈ %1$s-এর নামাজ (৫ ওয়াক্ত = ১ দিন)  
  `qada_made_up_so_far_of`
- EN: day streak  
  BN: দিন টানা  
  `qada_day_streak`
- EN: 30 days  
  BN: ৩০ দিন  
  `qada_30_days`
- EN: 7 days  
  BN: ৭ দিন  
  `qada_7_days`
- EN: at %1$s a day  
  BN: দিনে %1$s করে  
  `qada_at_a_day`
- EN: at this pace  
  BN: এই গতিতে  
  `qada_at_this_pace`
- EN: log to estimate  
  BN: অনুমানের জন্য লিখুন  
  `qada_log_to_estimate`
- EN: a day now  
  BN: এখন প্রতিদিন  
  `qada_a_day_now`
- EN: All recorded qada is complete. MashaAllah!  
  BN: সব কাযা আদায় সম্পন্ন হয়েছে। মাশাআল্লাহ!  
  `qada_all_recorded_qada_is_complete`
- EN: One row per day, then per month and year: the list stays short however many prayers you log.  
  BN: প্রতিদিনের জন্য এক সারি, পরে মাস ও বছর অনুযায়ী: যত নামাজই লিখুন, তালিকা ছোট থাকে।  
  `qada_one_row_per_day_then`
- EN: %1$s d ·  
  BN: %1$s দিন ·  
  `qada_d`
- EN: Edit day  
  BN: দিন সম্পাদনা  
  `qada_edit_day`
- EN: Undo last  
  BN: শেষটি বাতিল  
  `qada_undo_last`
- EN: Changes save right away and update totals.  
  BN: পরিবর্তন সঙ্গে সঙ্গে সংরক্ষিত হয় এবং মোট হিসাব হালনাগাদ হয়।  
  `qada_changes_save_right_away_and`
- EN: One more %1$s  
  BN: আরও একটি %1$s  
  `qada_one_more`
- EN: One fewer %1$s  
  BN: %1$s একটি কমান  
  `qada_one_fewer`
- EN: Expand  
  BN: খুলুন  
  `qada_expand`
- EN: Collapse  
  BN: গুটিয়ে নিন  
  `qada_collapse`
- EN: EARLIER · FOLDED BY WEEK AND MONTH  
  BN: আগের হিসাব · সপ্তাহ ও মাস অনুযায়ী গোটানো  
  `qada_earlier_folded_by_week_and`
- EN: Nothing logged yet. Tap +1 above each time you finish a make-up prayer.  
  BN: এখনো কিছু লেখা হয়নি। প্রতিবার একটি কাযা নামাজ আদায়ের পর ওপরের +১ চাপুন।  
  `qada_nothing_logged_yet_tap_1`
- EN: made up · this week %1$s  
  BN: আদায় · এই সপ্তাহে %1$s  
  `qada_made_up_this_week`
- EN: Yesterday · %1$s  
  BN: গতকাল · %1$s  
  `qada_yesterday`
- EN: Today · %1$s  
  BN: আজ · %1$s  
  `qada_today`
- EN: Add %1$s %2$s  
  BN: %1$sটি %2$s যোগ করুন  
  `qada_add`
- EN: One more  
  BN: আরও একটি  
  `qada_one_more_2`
- EN: One fewer  
  BN: একটি কম  
  `qada_one_fewer_2`
- EN: For catching up a batch at once. Logged as one entry; one Undo removes it.  
  BN: একসাথে কয়েকটি যোগ করার জন্য। একটি রেকর্ড হিসেবে লেখা হয়; একবার বাতিল করলেই মুছে যায়।  
  `qada_for_catching_up_a_batch`
- EN: Add several %1$s  
  BN: কয়েকটি %1$s যোগ করুন  
  `qada_add_several`
- EN: Add one %1$s  
  BN: একটি %1$s যোগ করুন  
  `qada_add_one`
- EN: +N  
  BN: +কয়েক  
  `qada_n`
- EN: %1$s left  
  BN: %1$s বাকি  
  `qada_left_2`
- EN: Done today ·  
  BN: আজ আদায় ·  
  `qada_done_today`
- EN: %1$s done today, %2$s times  
  BN: %1$s আজ আদায় হয়েছে, %2$s বার  
  `qada_done_today_times`
- EN: +1 full day (5)  
  BN: +১ পূর্ণ দিন (৫)  
  `qada_1_full_day_5`
- EN: %1$s to goal  
  BN: লক্ষ্যে বাকি %1$s  
  `qada_to_goal`
- EN: Goal reached  
  BN: লক্ষ্য পূরণ হয়েছে  
  `qada_goal_reached`
- EN: today  
  BN: আজ  
  `qada_today_2`
- EN: of %1$s today  
  BN: / %1$s আজ  
  `qada_of_today`
- EN: prayers still to go  
  BN: নামাজ এখনো বাকি  
  `qada_prayers_still_to_go`
- EN: Reset  
  BN: রিসেট  
  `qada_reset_2`
- EN: This deletes your debt and the whole make-up log. It can't be undone.  
  BN: এতে আপনার বকেয়া ও কাযা আদায়ের পুরো রেকর্ড মুছে যাবে। এটি ফেরানো যাবে না।  
  `qada_this_deletes_your_debt_and`
- EN: Reset qada tracker?  
  BN: কাযা ট্র্যাকার রিসেট করবেন?  
  `qada_reset_qada_tracker`
- EN: last 30 days  
  BN: গত ৩০ দিন  
  `qada_last_30_days`
- EN: Pace & finish  
  BN: গতি ও সমাপ্তি  
  `qada_pace_finish`
- EN: done / owed  
  BN: আদায় / বকেয়া  
  `qada_done_owed`
- EN: Progress by prayer  
  BN: নামাজ অনুযায়ী অগ্রগতি  
  `qada_progress_by_prayer`
- EN: one row per day  
  BN: প্রতিদিন এক সারি  
  `qada_one_row_per_day`
- EN: tap +1 as often as you pray  
  BN: যতবার আদায় করবেন ততবার +১ চাপুন  
  `qada_tap_1_as_often_as`
- EN: Log today  
  BN: আজকের হিসাব  
  `qada_log_today`
- EN: all qada  
  BN: সব কাযা  
  `qada_all_qada`
- EN: Overview  
  BN: সারসংক্ষেপ  
  `qada_overview`
- EN: Totals updated  
  BN: মোট হিসাব হালনাগাদ হয়েছে  
  `qada_totals_updated`
- EN: Last log removed  
  BN: শেষ রেকর্ড মুছে ফেলা হয়েছে  
  `qada_last_log_removed`
- EN: %1$s +%2$s · ×%3$s today  
  BN: %1$s +%2$s · আজ ×%3$s  
  `qada_today_3`
- EN: Full day logged · %1$s prayers  
  BN: পূর্ণ দিন যোগ হয়েছে · %1$sটি নামাজ  
  `qada_full_day_logged_prayers`
- EN: Daily goal reached · MashaAllah  
  BN: দৈনিক লক্ষ্য পূরণ হয়েছে · মাশাআল্লাহ  
  `qada_daily_goal_reached_mashaallah`
- EN: Nothing to undo  
  BN: বাতিল করার মতো কিছু নেই  
  `qada_nothing_to_undo`
- EN: Full day  
  BN: পূর্ণ দিন  
  `qada_full_day`
- EN: Could not load your qada tracker  
  BN: আপনার কাযা ট্র্যাকার লোড করা যায়নি  
  `qada_could_not_load_your_qada`
- EN: UNDO  
  BN: বাতিল  
  `qada_undo_caps`
- EN: today  
  BN: আজ  
  `qada_today_lower`

## reminder

- EN: Daily summary  
  BN: দৈনিক সারাংশ  
  `reminder_daily`
- EN: Weekly summary  
  BN: সাপ্তাহিক সারাংশ  
  `reminder_weekly`
- EN: %1$s · opens History on that day  
  BN: %1$s · সেই দিনের ইতিহাস খুলবে  
  `reminder_daily_sub`
- EN: Sunday %1$s · opens History on that week  
  BN: রবিবার %1$s · সেই সপ্তাহের ইতিহাস খুলবে  
  `reminder_weekly_sub`
- EN: Enable daily summary notification  
  BN: দৈনিক সারাংশের নোটিফিকেশন চালু করুন  
  `reminder_daily_toggle`
- EN: Enable weekly summary notification  
  BN: সাপ্তাহিক সারাংশের নোটিফিকেশন চালু করুন  
  `reminder_weekly_toggle`
- EN: Change time  
  BN: সময় বদলান  
  `reminder_change_time`
- EN: A snapshot of your day or week so far. Android may delay delivery; weekly reports can catch up within 24 hours after Sunday's time. No internet is needed.  
  BN: আপনার দিন বা সপ্তাহের এখন পর্যন্ত একটি চিত্র। অ্যান্ড্রয়েড পাঠাতে দেরি করতে পারে; সাপ্তাহিক রিপোর্ট রবিবারের নির্ধারিত সময়ের ২৪ ঘণ্টার মধ্যে আসতে পারে। ইন্টারনেট লাগে না।  
  `reminder_note`
- EN: Android notifications or this channel are blocked.  
  BN: অ্যান্ড্রয়েড নোটিফিকেশন বা এই চ্যানেলটি বন্ধ করা আছে।  
  `reminder_blocked`
- EN: Open notification settings  
  BN: নোটিফিকেশন সেটিংস খুলুন  
  `reminder_open_settings`
- EN: Notifications are blocked. Summary notifications remain off.  
  BN: নোটিফিকেশন বন্ধ করা আছে। সারাংশের নোটিফিকেশন বন্ধই থাকবে।  
  `reminder_denied`

## drill

- EN: History  
  BN: ইতিহাস  
  `drill_back`
- EN: %1$s qada made up  
  BN: %1$s কাযা আদায়  
  `drill_related_qada`
- EN: %1$s Sunnah  
  BN: %1$s সুন্নত  
  `drill_related_sunnah`
- EN: %1$s fard prayed  
  BN: %1$s ফরজ আদায়  
  `drill_related_fard`
- EN: Set %1$s alarm  
  BN: %1$s নামাজের অ্যালার্ম দিন  
  `drill_alarm`
- EN: active days  
  BN: সক্রিয় দিন  
  `drill_active_days`
- EN: %1$d%% of days in this period  
  BN: এই সময়কালের %1$d%% দিন  
  `drill_rate`
- EN: Current streak: %1$s  
  BN: বর্তমান ধারাবাহিকতা: %1$s  
  `drill_streak`
- EN: Show daily history  
  BN: দৈনিক ইতিহাস দেখুন  
  `drill_show_daily`
- EN: Hide daily history  
  BN: দৈনিক ইতিহাস লুকান  
  `drill_hide_daily`
- EN: Personal daily target: %1$s  
  BN: ব্যক্তিগত দৈনিক লক্ষ্য: %1$s  
  `drill_target`
- EN: Free counting · no daily target  
  BN: মুক্ত গণনা · দৈনিক লক্ষ্য নেই  
  `drill_free`
- EN: %1$s minutes  
  BN: %1$s মিনিট  
  `drill_quran_minutes`

## coach

- EN: More tips  
  BN: আরও পরামর্শ  
  `coach_more`
- EN: Less  
  BN: কম দেখুন  
  `coach_less`
- EN: Made on your phone from your own logs  
  BN: আপনার নিজের তথ্য থেকে ফোনেই তৈরি  
  `coach_private`
- EN: Not helpful  
  BN: কাজে লাগেনি  
  `coach_not_helpful`
- EN: Hide coach  
  BN: পরামর্শক লুকান  
  `coach_hide`
- EN: Show coach  
  BN: পরামর্শক দেখুন  
  `coach_show`
- EN: Welcome. Mark your prayers each day and your coach will reflect on your week here, privately on this phone.  
  BN: স্বাগতম। প্রতিদিন আপনার নামাজ চিহ্নিত করুন, আপনার পরামর্শক এই ফোনেই গোপনে এখানে আপনার সপ্তাহ নিয়ে পর্যালোচনা করবে।  
  `coach_welcome`
- EN: May Allah make it easy. Keep marking your prayers; your weekly reflection appears after a few days.  
  BN: আল্লাহ সহজ করে দিন। নামাজ চিহ্নিত করতে থাকুন; কয়েক দিন পর আপনার সাপ্তাহিক পর্যালোচনা দেখা যাবে।  
  `coach_starting`
- EN: Alhamdulillah, every fard prayer was prayed this week (%1$d of %2$d).  
  BN: আলহামদুলিল্লাহ, এই সপ্তাহে প্রতিটি ফরজ নামাজ আদায় হয়েছে (%2$d-এর মধ্যে %1$d)।  
  `coach_all`
- EN: Alhamdulillah, a strong week. You prayed %1$d of %2$d fard.  
  BN: আলহামদুলিল্লাহ, ভালো একটি সপ্তাহ। আপনি %2$d-এর মধ্যে %1$d ফরজ আদায় করেছেন।  
  `coach_strong`
- EN: May Allah make it easy. You prayed %1$d of %2$d fard this week, and every prayer counts.  
  BN: আল্লাহ সহজ করে দিন। এই সপ্তাহে আপনি %2$d-এর মধ্যে %1$d ফরজ আদায় করেছেন, আর প্রতিটি নামাজই মূল্যবান।  
  `coach_some`
- EN: %1$s was on time all 7 days.  
  BN: %1$s সাত দিনই সময়মতো হয়েছে।  
  `coach_perfect`
- EN: Your %1$s was your best in 5 weeks.  
  BN: গত ৫ সপ্তাহের মধ্যে আপনার %1$s এবার সবচেয়ে ভালো ছিল।  
  `coach_best`
- EN: qada pace  
  BN: কাযার গতি  
  `coach_best_qada`
- EN: Quran reading  
  BN: কুরআন তিলাওয়াত  
  `coach_best_quran`
- EN: Sunnah  
  BN: সুন্নত  
  `coach_best_sunnah`
- EN: "The most beloved deeds to Allah are those done consistently, even if small." — Bukhari & Muslim  
  BN: "আল্লাহর কাছে সবচেয়ে প্রিয় আমল হলো যা নিয়মিত করা হয়, যদিও তা অল্প হয়।" — বুখারি ও মুসলিম  
  `coach_quote`

## tip

- EN: Mark today's prayers  
  BN: আজকের নামাজ চিহ্নিত করুন  
  `tip_start_title`
- EN: Tap each prayer once you've prayed it. A few days are enough for real insights.  
  BN: প্রতিটি নামাজ আদায়ের পর তাতে ট্যাপ করুন। কয়েক দিনেই কার্যকর পর্যালোচনা পাওয়া যাবে।  
  `tip_start_body`
- EN: Open today's tracker  
  BN: আজকের ট্র্যাকার খুলুন  
  `tip_start_action`
- EN: Bring %1$s back on time  
  BN: %1$s আবার সময়মতো আদায় করুন  
  `tip_ontime_title`
- EN: On time on %1$d days, down from %2$d. An alarm before %3$s's iqamah often helps.  
  BN: %1$d দিন সময়মতো হয়েছে, আগে ছিল %2$d দিন। %3$s নামাজের ইকামতের আগে একটি অ্যালার্ম প্রায়ই সাহায্য করে।  
  `tip_ontime_drop`
- EN: On time on %1$d of %2$d days. An alarm before %3$s's iqamah often helps.  
  BN: %2$d দিনের মধ্যে %1$d দিন সময়মতো হয়েছে। %3$s নামাজের ইকামতের আগে একটি অ্যালার্ম প্রায়ই সাহায্য করে।  
  `tip_ontime_low`
- EN: Set %1$s alarm  
  BN: %1$s নামাজের অ্যালার্ম দিন  
  `tip_ontime_action`
- EN: Make up the missed prayer  
  BN: ছুটে যাওয়া নামাজটি কাযা করুন  
  `tip_missed_title_one`
- EN: Make up %1$d missed prayers  
  BN: ছুটে যাওয়া %1$dটি নামাজ কাযা করুন  
  `tip_missed_title_many`
- EN: Log missed prayers as qada once prayed, so nothing is left behind.  
  BN: ছুটে যাওয়া নামাজ আদায়ের পর কাযা হিসেবে লিখে রাখুন, যাতে কিছু বাদ না পড়ে।  
  `tip_missed_body`
- EN: Open Qada  
  BN: কাযা খুলুন  
  `tip_qada_action`
- EN: One page after %1$s  
  BN: %1$s নামাজের পর এক পৃষ্ঠা  
  `tip_quran_title`
- EN: One page after a prayer  
  BN: যেকোনো নামাজের পর এক পৃষ্ঠা  
  `tip_quran_title_any`
- EN: Quran on %1$d days, down from %2$d.  
  BN: %1$d দিন কুরআন পড়া হয়েছে, আগে ছিল %2$d দিন।  
  `tip_quran_drop`
- EN: Quran on %1$d of 7 days.  
  BN: ৭ দিনের মধ্যে %1$d দিন কুরআন পড়া হয়েছে।  
  `tip_quran_low`
- EN: You're steady at %1$s, so read one page right after it.  
  BN: %1$s নামাজে আপনি নিয়মিত, তাই এর ঠিক পরেই এক পৃষ্ঠা পড়ুন।  
  `tip_quran_anchor`
- EN: Pair one page with a prayer you never miss.  
  BN: যে নামাজ কখনো ছাড়েন না, তার সাথে এক পৃষ্ঠা যুক্ত করুন।  
  `tip_quran_any`
- EN: Quran reminders  
  BN: কুরআন রিমাইন্ডার  
  `tip_quran_action`
- EN: Return to %1$s  
  BN: আবার %1$s শুরু করুন  
  `tip_sunnah_title`
- EN: Return to your Sunnah  
  BN: আপনার সুন্নতে ফিরে আসুন  
  `tip_sunnah_title_any`
- EN: Sunnah rakaat fell from %1$d to %2$d.  
  BN: সুন্নত রাকাত %1$d থেকে কমে %2$d হয়েছে।  
  `tip_sunnah_body`
- EN: It was missed on the same days as late %1$s. Fix one and you fix both.  
  BN: যেসব দিনে %1$s দেরিতে হয়েছে, সেসব দিনেই এটি ছুটেছে। একটি ঠিক করলে দুটোই ঠিক হবে।  
  `tip_sunnah_linked`
- EN: Pray it right beside the fard, before you get up.  
  BN: ফরজের সাথে সাথেই, উঠে যাওয়ার আগে এটি আদায় করুন।  
  `tip_sunnah_beside`
- EN: Open Nafl  
  BN: নফল খুলুন  
  `tip_nafl_action`
- EN: Keep a small daily dhikr  
  BN: প্রতিদিন অল্প যিকির রাখুন  
  `tip_dhikr_title`
- EN: Even 33 SubhanAllah after one prayer keeps the habit alive.  
  BN: এক ওয়াক্ত নামাজের পর মাত্র ৩৩ বার সুবহানাল্লাহ পড়লেও অভ্যাসটি টিকে থাকে।  
  `tip_dhikr_body`
- EN: Open counters  
  BN: কাউন্টার খুলুন  
  `tip_dhikr_action`
- EN: Set a small daily qada goal  
  BN: ছোট একটি দৈনিক কাযা লক্ষ্য নিন  
  `tip_goal_title`
- EN: A goal of a few prayers a day turns %1$s into a steady, reachable plan.  
  BN: দিনে কয়েকটি নামাজের লক্ষ্য %1$s-কে একটি স্থির ও অর্জনযোগ্য পরিকল্পনায় পরিণত করে।  
  `tip_goal_body`

## nafl

- EN: See your nafl history  
  BN: আপনার নফলের ইতিহাস দেখুন  
  `nafl_see_history`
- EN: Before Fajr  
  BN: ফজরের আগে  
  `nafl_item_fajr_before`
- EN: Before Dhuhr  
  BN: যোহরের আগে  
  `nafl_item_dhuhr_before`
- EN: After Dhuhr  
  BN: যোহরের পরে  
  `nafl_item_dhuhr_after`
- EN: After Maghrib  
  BN: মাগরিবের পরে  
  `nafl_item_maghrib_after`
- EN: After Isha  
  BN: এশার পরে  
  `nafl_item_isha_after`
- EN: Before Asr  
  BN: আসরের আগে  
  `nafl_item_asr_before`
- EN: Witr  
  BN: বিতর  
  `nafl_item_witr`
- EN: Quran reading  
  BN: কুরআন তিলাওয়াত  
  `nafl_item_quran`
- EN: Tahajjud  
  BN: তাহাজ্জুদ  
  `nafl_item_tahajjud`
- EN: Tasbih / dhikr  
  BN: তাসবিহ / যিকির  
  `nafl_item_dhikr`
- EN: Ruqyah  
  BN: রুকইয়াহ  
  `nafl_item_ruqyah`
- EN: Duha  
  BN: চাশত (দুহা)  
  `nafl_item_duha`
- EN: Istighfar  
  BN: ইস্তিগফার  
  `nafl_item_istighfar`
- EN: Durud / Salawat  
  BN: দরুদ  
  `nafl_item_salawat`
- EN: SubhanAllah  
  BN: সুবহানাল্লাহ  
  `nafl_item_subhanallah`
- EN: Alhamdulillah  
  BN: আলহামদুলিল্লাহ  
  `nafl_item_alhamdulillah`
- EN: Allahu Akbar  
  BN: আল্লাহু আকবার  
  `nafl_item_allahuakbar`
- EN: La ilaha illallah  
  BN: লা ইলাহা ইল্লাল্লাহ  
  `nafl_item_lailaha`
- EN: %1$s · daily Sunnah  
  BN: %1$s · দৈনিক সুন্নত  
  `nafl_daily_sunnah`
- EN: %1$s · optional slot  
  BN: %1$s · ঐচ্ছিক  
  `nafl_optional_slot`
- EN: %1$s / %2$s daily target  
  BN: %1$s / %2$s দৈনিক লক্ষ্য  
  `nafl_count_target`
- EN: %1$s counted  
  BN: %1$s গণনা হয়েছে  
  `nafl_counted`
- EN: This counter is hidden or unavailable  
  BN: এই কাউন্টারটি লুকানো বা পাওয়া যাচ্ছে না  
  `nafl_db_this_counter_is_hidden_or`
- EN: Counter not found  
  BN: কাউন্টার পাওয়া যায়নি  
  `nafl_db_counter_not_found`
- EN: A reminder already exists at this time  
  BN: এই সময়ে আগেই একটি রিমাইন্ডার আছে  
  `nafl_a_reminder_already_exists_at`
- EN: You can set up to 12 reminders  
  BN: সর্বোচ্চ ১২টি রিমাইন্ডার দেওয়া যায়  
  `nafl_you_can_set_up_to`
- EN: Limit reached (50 custom items)  
  BN: সীমা শেষ (৫০টি নিজস্ব আইটেম)  
  `nafl_limit_reached_50_custom_items`
- EN: Unknown worship item  
  BN: অজানা ইবাদতের আইটেম  
  `nafl_unknown_worship_item`
- EN: Future days cannot be logged  
  BN: ভবিষ্যতের দিনের জন্য লেখা যায় না  
  `nafl_future_days_cannot_be_logged`
- EN: Save  
  BN: সংরক্ষণ করুন  
  `nafl_save`
- EN: Enter an hour from 1 to 12 and minute from 0 to 59.  
  BN: ঘণ্টা ১ থেকে ১২ এবং মিনিট ০ থেকে ৫৯-এর মধ্যে দিন।  
  `nafl_enter_an_hour_from_1`
- EN: Sound uses the Android default alarm tone once. Manage volume and channels in Notification settings.  
  BN: শব্দ হিসেবে অ্যান্ড্রয়েডের ডিফল্ট অ্যালার্ম টোন একবার বাজে। ভলিউম ও চ্যানেল নোটিফিকেশন সেটিংসে নিয়ন্ত্রণ করুন।  
  `nafl_sound_uses_the_android_default`
- EN: Use alarm sound  
  BN: অ্যালার্মের শব্দ ব্যবহার করুন  
  `nafl_use_alarm_sound`
- EN: Enable reminder  
  BN: রিমাইন্ডার চালু করুন  
  `nafl_enable_reminder`
- EN: Minute (0–59)  
  BN: মিনিট (০–৫৯)  
  `nafl_minute_0_59`
- EN: Hour (1–12)  
  BN: ঘণ্টা (১–১২)  
  `nafl_hour_1_12`
- EN: Daily time (12-hour clock). Reminders start off.  
  BN: দৈনিক সময় (১২ ঘণ্টার ঘড়ি)। রিমাইন্ডার শুরুতে বন্ধ থাকে।  
  `nafl_daily_time_12_hour_clock`
- EN: Quran reading reminder  
  BN: কুরআন তিলাওয়াতের রিমাইন্ডার  
  `nafl_quran_reading_reminder`
- EN: Changing type or target keeps all previous counts.  
  BN: ধরন বা লক্ষ্য বদলালেও আগের সব গণনা থেকে যায়।  
  `nafl_changing_type_or_target_keeps`
- EN: Daily target (optional)  
  BN: দৈনিক লক্ষ্য (ঐচ্ছিক)  
  `nafl_daily_target_optional`
- EN: Daily checkbox / manual count  
  BN: দৈনিক চেকবক্স / নিজে লেখা গণনা  
  `nafl_daily_checkbox_manual_count`
- EN: Tap counter · counts persist each day  
  BN: ট্যাপ কাউন্টার · প্রতিদিনের গণনা সংরক্ষিত থাকে  
  `nafl_tap_counter_counts_persist_each`
- EN: Counter item  
  BN: কাউন্টার আইটেম  
  `nafl_counter_item`
- EN: Name  
  BN: নাম  
  `nafl_name`
- EN: Rename item  
  BN: আইটেমের নাম বদলান  
  `nafl_rename_item`
- EN: Add custom item  
  BN: নিজস্ব আইটেম যোগ করুন  
  `nafl_add_custom_item`
- EN: Enter a valid count, up to 10000 pages and 1440 minutes.  
  BN: সঠিক সংখ্যা দিন, সর্বোচ্চ ১০০০০ পৃষ্ঠা ও ১৪৪০ মিনিট।  
  `nafl_enter_a_valid_count_up`
- EN: Pages/minutes do not check Completed automatically.  
  BN: পৃষ্ঠা/মিনিট দিলে নিজে থেকে সম্পন্ন চিহ্নিত হয় না।  
  `nafl_pages_minutes_do_not_check`
- EN: Minutes (optional)  
  BN: মিনিট (ঐচ্ছিক)  
  `nafl_minutes_optional`
- EN: Pages (optional)  
  BN: পৃষ্ঠা (ঐচ্ছিক)  
  `nafl_pages_optional`
- EN: Count (0–10000)  
  BN: সংখ্যা (০–১০০০০)  
  `nafl_count_0_10000`
- EN: Count (0–1000000)  
  BN: সংখ্যা (০–১০০০০০০)  
  `nafl_count_0_1000000`
- EN: Completed  
  BN: সম্পন্ন  
  `nafl_completed`
- EN: Edit  
  BN: সম্পাদনা  
  `nafl_edit`
- EN: Edit %1$s  
  BN: %1$s সম্পাদনা করুন  
  `nafl_edit_2`
- EN: %1$s logged  
  BN: %1$s লেখা হয়েছে  
  `nafl_logged`
- EN: %1$s pages · %2$s min  
  BN: %1$s পৃষ্ঠা · %2$s মিনিট  
  `nafl_pages_min`
- EN: Mark %1$s  
  BN: %1$s চিহ্নিত করুন  
  `nafl_mark`
- EN: Count  
  BN: গুনুন  
  `nafl_count`
- EN: Notification settings  
  BN: নোটিফিকেশন সেটিংস  
  `nafl_notification_settings`
- EN: Notifications are blocked. Allow them in Android settings to receive reminders.  
  BN: নোটিফিকেশন বন্ধ আছে। রিমাইন্ডার পেতে অ্যান্ড্রয়েড সেটিংসে অনুমতি দিন।  
  `nafl_notifications_are_blocked_allow_them`
- EN: Delivery follows your device time zone and Android notification settings. Without exact-alarm access it may be delayed. Alarm sound is a notification sound, not a full-screen or continuous alarm.  
  BN: রিমাইন্ডার আপনার ডিভাইসের টাইম জোন ও অ্যান্ড্রয়েডের নোটিফিকেশন সেটিংস অনুসরণ করে। নির্দিষ্ট সময়ের অ্যালার্মের অনুমতি না থাকলে দেরি হতে পারে। অ্যালার্মের শব্দ একটি নোটিফিকেশন শব্দ, পূর্ণ স্ক্রিন বা একটানা অ্যালার্ম নয়।  
  `nafl_delivery_follows_your_device_time`
- EN: Add reminder  
  BN: রিমাইন্ডার যোগ করুন  
  `nafl_add_reminder`
- EN: No reminders set  
  BN: কোনো রিমাইন্ডার নেই  
  `nafl_no_reminders_set`
- EN: Delete  
  BN: মুছুন  
  `nafl_delete`
- EN: Enable Quran reminder at %1$s  
  BN: %1$s-এর কুরআন রিমাইন্ডার চালু করুন  
  `nafl_enable_quran_reminder_at`
- EN: Notification · tap to edit  
  BN: নোটিফিকেশন · সম্পাদনা করতে ট্যাপ করুন  
  `nafl_notification_tap_to_edit`
- EN: Alarm sound · tap to edit  
  BN: অ্যালার্মের শব্দ · সম্পাদনা করতে ট্যাপ করুন  
  `nafl_alarm_sound_tap_to_edit`
- EN: Off by default. Choose one or more daily times; notification-style unless alarm sound is enabled.  
  BN: ডিফল্টভাবে বন্ধ। এক বা একাধিক দৈনিক সময় বেছে নিন; অ্যালার্মের শব্দ চালু না করলে সাধারণ নোটিফিকেশন আসবে।  
  `nafl_off_by_default_choose_one`
- EN: More green = more items completed. Zero is not a judgement.  
  BN: যত বেশি সবুজ, তত বেশি আইটেম সম্পন্ন। শূন্য মানে কোনো বিচার নয়।  
  `nafl_more_green_more_items_completed`
- EN: worship items  
  BN: ইবাদত  
  `nafl_worship_items`
- EN: Tap a past day to log. Intensity = completed worship items; blank = not tracked yet.  
  BN: লিখতে আগের কোনো দিনে ট্যাপ করুন। রঙের গাঢ়ত্ব = সম্পন্ন ইবাদত; ফাঁকা = এখনো ট্র্যাক হয়নি।  
  `nafl_tap_a_past_day_to`
- EN: Calendar  
  BN: ক্যালেন্ডার  
  `nafl_calendar`
- EN: Customize worship  
  BN: ইবাদতের তালিকা সাজান  
  `nafl_customize_worship`
- EN: Check off a deed. Count opens today’s tasbih; Edit can backfill counts. Quran pages and minutes are optional.  
  BN: আমল চিহ্নিত করুন। “গুনুন” চাপলে আজকের তাসবিহ খুলবে; “সম্পাদনা” দিয়ে আগের গণনা যোগ করা যায়। কুরআনের পৃষ্ঠা ও মিনিট ঐচ্ছিক।  
  `nafl_check_off_a_deed_count`
- EN: Other worship  
  BN: অন্যান্য ইবাদত  
  `nafl_other_worship`
- EN: Optional slots never increase the 12-rakaat total. Witr and other practices vary; customize to suit yours.  
  BN: ঐচ্ছিক আইটেম ১২ রাকাতের মোট হিসাব বাড়ায় না। বিতর ও অন্যান্য আমল ভিন্ন হতে পারে; নিজের মতো সাজিয়ে নিন।  
  `nafl_optional_slots_never_increase_the`
- EN: 12 rakaat: 2 before Fajr, 4 + 2 Dhuhr, 2 after Maghrib, 2 after Isha  
  BN: ১২ রাকাত: ফজরের আগে ২, যোহরে ৪ + ২, মাগরিবের পরে ২, এশার পরে ২  
  `nafl_12_rakaat_2_before_fajr`
- EN: Daily Sunnah  
  BN: দৈনিক সুন্নত  
  `nafl_daily_sunnah_2`
- EN: Next logging day  
  BN: পরের দিন  
  `nafl_next_logging_day`
- EN: Previous logging day  
  BN: আগের দিন  
  `nafl_previous_logging_day`
- EN: A private space for optional worship. Every effort counts.  
  BN: নফল ইবাদতের জন্য একটি ব্যক্তিগত জায়গা। প্রতিটি চেষ্টাই মূল্যবান।  
  `nafl_a_private_space_for_optional`
- EN: Small deeds, steady habits  
  BN: ছোট আমল, স্থায়ী অভ্যাস  
  `nafl_small_deeds_steady_habits`
- EN: Sunnah rakaat  
  BN: সুন্নত রাকাত  
  `nafl_sunnah_rakaat`
- EN: Show %1$s  
  BN: %1$s দেখান  
  `nafl_show`
- EN: Hide items without losing history. Tap a name to rename it.  
  BN: ইতিহাস না হারিয়ে আইটেম লুকান। নাম বদলাতে নামে ট্যাপ করুন।  
  `nafl_hide_items_without_losing_history`
- EN: Notifications are not allowed. The Quran reminder remains off.  
  BN: নোটিফিকেশনের অনুমতি নেই। কুরআন রিমাইন্ডার বন্ধ থাকবে।  
  `nafl_notifications_are_not_allowed_the`
- EN: Loading optional worship…  
  BN: নফল ইবাদত লোড হচ্ছে…  
  `nafl_loading_optional_worship`
- EN: Could not load optional worship. Your saved history is unchanged.  
  BN: নফল ইবাদত লোড করা যায়নি। আপনার সংরক্ষিত ইতিহাস অপরিবর্তিত আছে।  
  `nafl_could_not_load_optional_worship`
- EN: Please check the entered value  
  BN: দেওয়া মানটি যাচাই করুন  
  `nafl_please_check_the_entered_value`
- EN: Could not load your Nafl tracker. Tap Retry; your saved history has not been deleted.  
  BN: আপনার নফল ট্র্যাকার লোড করা যায়নি। “আবার চেষ্টা করুন” চাপুন; আপনার সংরক্ষিত ইতিহাস মুছে যায়নি।  
  `nafl_could_not_load_your_nafl`

## calc

- EN: Authority of Dubai (UAE)  
  BN: দুবাই কর্তৃপক্ষ (সংযুক্ত আরব আমিরাত)  
  `calc_authority_of_dubai_uae`
- EN: Muslim World League  
  BN: মুসলিম ওয়ার্ল্ড লিগ  
  `calc_muslim_world_league`
- EN: Umm al-Qura, Makkah  
  BN: উম্মুল কুরা, মক্কা  
  `calc_umm_al_qura_makkah`
- EN: Egyptian General Authority  
  BN: মিশরীয় সাধারণ কর্তৃপক্ষ  
  `calc_egyptian_general_authority`
- EN: University of Islamic Sciences, Karachi  
  BN: ইউনিভার্সিটি অব ইসলামিক সায়েন্সেস, করাচি  
  `calc_university_of_islamic_sciences_karachi`
- EN: ISNA (North America)  
  BN: ইসনা (উত্তর আমেরিকা)  
  `calc_isna_north_america`
- EN: Kuwait  
  BN: কুয়েত  
  `calc_kuwait`
- EN: Qatar  
  BN: কাতার  
  `calc_qatar`
- EN: Gulf Region  
  BN: উপসাগরীয় অঞ্চল  
  `calc_gulf_region`
- EN: Singapore / Malaysia  
  BN: সিঙ্গাপুর / মালয়েশিয়া  
  `calc_singapore_malaysia`
- EN: Diyanet, Turkey  
  BN: দিয়ানেত, তুরস্ক  
  `calc_diyanet_turkey`
- EN: Institute of Geophysics, Tehran  
  BN: ইনস্টিটিউট অব জিওফিজিক্স, তেহরান  
  `calc_institute_of_geophysics_tehran`
- EN: Moonsighting Committee  
  BN: চাঁদ দেখা কমিটি  
  `calc_moonsighting_committee`

## color

- EN: Green  
  BN: সবুজ  
  `color_green`
- EN: Gold  
  BN: সোনালি  
  `color_gold`
- EN: Teal  
  BN: টিল  
  `color_teal`
- EN: Blue  
  BN: নীল  
  `color_blue`
- EN: Purple  
  BN: বেগুনি  
  `color_purple`
- EN: Pink  
  BN: গোলাপি  
  `color_pink`
- EN: Orange  
  BN: কমলা  
  `color_orange`
- EN: White  
  BN: সাদা  
  `color_white`

## hijri

- EN: Muharram  
  BN: মহররম  
  `hijri_month_1`
- EN: Safar  
  BN: সফর  
  `hijri_month_2`
- EN: Rabi' al-Awwal  
  BN: রবিউল আউয়াল  
  `hijri_month_3`
- EN: Rabi' al-Thani  
  BN: রবিউস সানি  
  `hijri_month_4`
- EN: Jumada al-Ula  
  BN: জমাদিউল আউয়াল  
  `hijri_month_5`
- EN: Jumada al-Akhirah  
  BN: জমাদিউস সানি  
  `hijri_month_6`
- EN: Rajab  
  BN: রজব  
  `hijri_month_7`
- EN: Sha'ban  
  BN: শাবান  
  `hijri_month_8`
- EN: Ramadan  
  BN: রমজান  
  `hijri_month_9`
- EN: Shawwal  
  BN: শাওয়াল  
  `hijri_month_10`
- EN: Dhu al-Qi'dah  
  BN: জিলকদ  
  `hijri_month_11`
- EN: Dhu al-Hijjah  
  BN: জিলহজ  
  `hijri_month_12`
- EN: %1$s %2$s %3$s AH  
  BN: %1$s %2$s %3$s হিজরি  
  `hijri_format`

## holiday

- EN: Islamic New Year  
  BN: হিজরি নববর্ষ  
  `holiday_islamic_new_year`
- EN: Ashura  
  BN: আশুরা  
  `holiday_ashura`
- EN: Mawlid an-Nabi  
  BN: ঈদে মিলাদুন্নবী  
  `holiday_mawlid_an_nabi`
- EN: Isra and Mi'raj  
  BN: শবে মেরাজ  
  `holiday_isra_and_mi_raj`
- EN: Mid-Sha'ban  
  BN: শবে বরাত  
  `holiday_mid_sha_ban`
- EN: First day of Ramadan  
  BN: রমজানের প্রথম দিন  
  `holiday_first_day_of_ramadan`
- EN: Laylat al-Qadr (27th)  
  BN: লাইলাতুল কদর (২৭তম)  
  `holiday_laylat_al_qadr_27th`
- EN: Eid al-Fitr  
  BN: ঈদুল ফিতর  
  `holiday_eid_al_fitr`
- EN: Day of Arafah  
  BN: আরাফার দিন  
  `holiday_day_of_arafah`
- EN: Eid al-Adha  
  BN: ঈদুল আযহা  
  `holiday_eid_al_adha`

## sound

- EN: Adhan (full)  
  BN: আযান (পূর্ণ)  
  `sound_adhan_full_default`
- EN: System alarm sound  
  BN: সিস্টেম অ্যালার্মের শব্দ  
  `sound_system_alarm`
- EN: Adhan (full, ~2.5 min)  
  BN: আযান (পূর্ণ, প্রায় ২.৫ মিনিট)  
  `sound_adhan_full`
- EN: Adhan (short, ~40 s)  
  BN: আযান (সংক্ষিপ্ত, প্রায় ৪০ সেকেন্ড)  
  `sound_adhan_short`
- EN: Gentle chime  
  BN: মৃদু সুর  
  `sound_chime`
- EN: Custom sound  
  BN: নিজস্ব শব্দ  
  `sound_custom`
- EN: Ringtone  
  BN: রিংটোন  
  `sound_ringtone`

## update

- EN: GitHub rate limit reached. Try again in about %1$s min.  
  BN: গিটহাবের অনুরোধের সীমা শেষ। প্রায় %1$s মিনিট পর আবার চেষ্টা করুন।  
  `update_rate_limit_in`
- EN: GitHub rate limit reached. Try again later.  
  BN: গিটহাবের অনুরোধের সীমা শেষ। পরে আবার চেষ্টা করুন।  
  `update_rate_limit_later`
- EN: Install failed: %1$s  
  BN: ইনস্টল ব্যর্থ হয়েছে: %1$s  
  `update_install_failed_detail`
- EN: %1$s MB  
  BN: %1$s এমবি  
  `update_size`
- EN: %1$s / %2$s MB  
  BN: %1$s / %2$s এমবি  
  `update_progress_size`
- EN: Version %1$s (beta)  
  BN: সংস্করণ %1$s (বিটা)  
  `update_version_beta`
- EN: Version %1$s  
  BN: সংস্করণ %1$s  
  `update_version`
- EN: Update available: %1$s (beta)  
  BN: আপডেট পাওয়া যাচ্ছে: %1$s (বিটা)  
  `update_available_beta`
- EN: Update available: %1$s  
  BN: আপডেট পাওয়া যাচ্ছে: %1$s  
  `update_available_version`
- EN: Android couldn't start the background download. Open the app and tap Update to retry.  
  BN: অ্যান্ড্রয়েড ব্যাকগ্রাউন্ড ডাউনলোড শুরু করতে পারেনি। অ্যাপ খুলে আবার চেষ্টা করতে আপডেট চাপুন।  
  `update_download_worker_android_couldn_t_start_th`
- EN: Preparing verified download…  
  BN: যাচাইকৃত ডাউনলোড প্রস্তুত হচ্ছে…  
  `update_download_worker_preparing_verified_downlo`
- EN: %1$s%% · %2$s / %3$s KB  
  BN: %1$s%% · %2$s / %3$s কেবি  
  `update_download_worker_kb`
- EN: Downloading prayer app update  
  BN: Prayer App আপডেট ডাউনলোড হচ্ছে  
  `update_download_worker_downloading_prayer_app_up`
- EN: Install failed  
  BN: ইনস্টল ব্যর্থ হয়েছে  
  `update_manager_install_failed`
- EN: Not enough storage to install the update.  
  BN: আপডেট ইনস্টলের জন্য যথেষ্ট জায়গা নেই।  
  `update_manager_not_enough_storage_to_install`
- EN: Install blocked: this update is signed with a different key. Uninstall the current app (e.g. a debug build) and install from GitHub once.  
  BN: ইনস্টল আটকানো হয়েছে: এই আপডেটটি ভিন্ন কী দিয়ে স্বাক্ষরিত। বর্তমান অ্যাপটি (যেমন ডিবাগ বিল্ড) আনইনস্টল করে একবার গিটহাব থেকে ইনস্টল করুন।  
  `update_manager_install_blocked_this_update_is`
- EN: Install cancelled  
  BN: ইনস্টল বাতিল হয়েছে  
  `update_manager_install_cancelled`
- EN: Checksum changed since download. Download the update again.  
  BN: ডাউনলোডের পর চেকসাম বদলে গেছে। আপডেটটি আবার ডাউনলোড করুন।  
  `update_manager_checksum_changed_since_download_d`
- EN: checksum redirected to an untrusted address  
  BN: চেকসাম অবিশ্বস্ত ঠিকানায় পাঠানো হয়েছে  
  `update_manager_checksum_redirected_to_an_untrust`
- EN: HTTP %1$s  
  BN: HTTP %1$s  
  `update_manager_http`
- EN: untrusted checksum URL  
  BN: অবিশ্বস্ত চেকসাম লিংক  
  `update_manager_untrusted_checksum_url`
- EN: Couldn't save the update  
  BN: আপডেট সংরক্ষণ করা যায়নি  
  `update_manager_couldn_t_save_the_update`
- EN: The downloaded APK failed verification.  
  BN: ডাউনলোড করা APK যাচাইয়ে ব্যর্থ হয়েছে।  
  `update_manager_the_downloaded_apk_failed_verific`
- EN: Checksum mismatch: the download is corrupt or was tampered with.  
  BN: চেকসাম মেলেনি: ডাউনলোডটি নষ্ট বা পরিবর্তিত হয়েছে।  
  `update_manager_checksum_mismatch_the_download_is`
- EN: Size mismatch (got %1$s of %2$s bytes). Please retry.  
  BN: আকার মেলেনি (%2$s বাইটের মধ্যে %1$s পাওয়া গেছে)। আবার চেষ্টা করুন।  
  `update_manager_size_mismatch_got_of_bytes`
- EN: The update file is unexpectedly large. Download stopped.  
  BN: আপডেট ফাইলটি অপ্রত্যাশিতভাবে বড়। ডাউনলোড থামানো হয়েছে।  
  `update_manager_the_update_file_is_unexpectedly`
- EN: Download failed (HTTP %1$s)  
  BN: ডাউনলোড ব্যর্থ হয়েছে (HTTP %1$s)  
  `update_manager_download_failed_http`
- EN: Download restarted, please try again  
  BN: ডাউনলোড আবার শুরু হয়েছে, অনুগ্রহ করে আবার চেষ্টা করুন  
  `update_manager_download_restarted_please_try_aga`
- EN: Download was redirected to an untrusted address.  
  BN: ডাউনলোড অবিশ্বস্ত ঠিকানায় পাঠানো হয়েছে।  
  `update_manager_download_was_redirected_to_an`
- EN: The update file is unexpectedly large. Not downloading.  
  BN: আপডেট ফাইলটি অপ্রত্যাশিতভাবে বড়। ডাউনলোড করা হচ্ছে না।  
  `update_manager_the_update_file_is_unexpectedly_2`
- EN: Refusing to download from an untrusted address.  
  BN: অবিশ্বস্ত ঠিকানা থেকে ডাউনলোড করা হবে না।  
  `update_manager_refusing_to_download_from_an`
- EN: no releases published yet  
  BN: এখনো কোনো রিলিজ প্রকাশিত হয়নি  
  `update_manager_no_releases_published_yet`
- EN: empty cache  
  BN: ক্যাশ খালি  
  `update_manager_empty_cache`
- EN: Download failed. Tap Update to retry.  
  BN: ডাউনলোড ব্যর্থ হয়েছে। আবার চেষ্টা করতে আপডেট চাপুন।  
  `update_manager_download_failed_tap_update_to`
- EN: Download paused by the network; it will retry when connected.  
  BN: নেটওয়ার্কের কারণে ডাউনলোড থেমে আছে; সংযোগ পেলে আবার চেষ্টা করবে।  
  `update_manager_download_paused_by_the_network`
- EN: Couldn't start background download. Tap Update to retry.  
  BN: ব্যাকগ্রাউন্ড ডাউনলোড শুরু করা যায়নি। আবার চেষ্টা করতে আপডেট চাপুন।  
  `update_manager_couldn_t_start_background_downloa`
- EN: Couldn't read release info.  
  BN: রিলিজের তথ্য পড়া যায়নি।  
  `update_manager_couldn_t_read_release_info`
- EN: Couldn't reach GitHub (%1$s).  
  BN: গিটহাবে পৌঁছানো যায়নি (%1$s)।  
  `update_manager_couldn_t_reach_github`
- EN: You're offline. Check your connection and try again.  
  BN: আপনি অফলাইনে আছেন। সংযোগ দেখে আবার চেষ্টা করুন।  
  `update_manager_you_re_offline_check_your`
- EN: GitHub rate limit reached  
  BN: গিটহাবের অনুরোধের সীমা শেষ  
  `update_manager_github_rate_limit_reached`
- EN: The update is signed with a different key. Not installing.  
  BN: আপডেটটি ভিন্ন কী দিয়ে স্বাক্ষরিত। ইনস্টল করা হচ্ছে না।  
  `update_security_the_update_is_signed_with`
- EN: Couldn't read the APK signature. Not installing.  
  BN: APK-এর স্বাক্ষর পড়া যায়নি। ইনস্টল করা হচ্ছে না।  
  `update_security_couldn_t_read_the_apk`
- EN: The downloaded APK is not newer than the installed version (versionCode %1$s ≤ %2$s).  
  BN: ডাউনলোড করা APK ইনস্টল করা সংস্করণের চেয়ে নতুন নয় (versionCode %1$s ≤ %2$s)।  
  `update_security_the_downloaded_apk_is_not`
- EN: The downloaded APK is a different app (%1$s). Not installing.  
  BN: ডাউনলোড করা APK ভিন্ন একটি অ্যাপ (%1$s)। ইনস্টল করা হচ্ছে না।  
  `update_security_the_downloaded_apk_is_a`
- EN: The downloaded file is not a valid APK.  
  BN: ডাউনলোড করা ফাইলটি বৈধ APK নয়।  
  `update_security_the_downloaded_file_is_not`
- EN: Release notes  
  BN: রিলিজ নোট  
  `update_ui_release_notes`
- EN: Get pre-release builds from GitHub  
  BN: গিটহাব থেকে প্রি-রিলিজ বিল্ড নিন  
  `update_ui_get_pre_release_builds_from`
- EN: Include beta releases  
  BN: বিটা রিলিজ অন্তর্ভুক্ত করুন  
  `update_ui_include_beta_releases`
- EN: Check only on unmetered networks  
  BN: শুধু সীমাহীন নেটওয়ার্কে খুঁজুন  
  `update_ui_check_only_on_unmetered_networks`
- EN: Wi-Fi only  
  BN: শুধু ওয়াই-ফাই  
  `update_ui_wi_fi_only`
- EN: On app resume (5-minute throttle) and about every 15 minutes when connected  
  BN: অ্যাপে ফিরলে (৫ মিনিটের ব্যবধান) এবং সংযোগ থাকলে প্রায় প্রতি ১৫ মিনিটে  
  `update_ui_on_app_resume_5_minute`
- EN: Auto-check for updates  
  BN: স্বয়ংক্রিয়ভাবে আপডেট খুঁজুন  
  `update_ui_auto_check_for_updates`
- EN: Download & install  
  BN: ডাউনলোড ও ইনস্টল  
  `update_ui_download_install`
- EN: Retry download  
  BN: আবার ডাউনলোড করুন  
  `update_ui_retry_download`
- EN: Installing… confirm in the system dialog  
  BN: ইনস্টল হচ্ছে… সিস্টেম ডায়ালগে নিশ্চিত করুন  
  `update_ui_installing_confirm_in_the_system`
- EN: Install update  
  BN: আপডেট ইনস্টল করুন  
  `update_ui_install_update`
- EN: Pause  
  BN: বিরতি  
  `update_ui_pause`
- EN: Full release notes  
  BN: পূর্ণ রিলিজ নোট  
  `update_ui_full_release_notes`
- EN: Check for updates  
  BN: আপডেট খুঁজুন  
  `update_ui_check_for_updates`
- EN: You're on the latest version  
  BN: আপনি সর্বশেষ সংস্করণ ব্যবহার করছেন  
  `update_ui_you_re_on_the_latest`
- EN: Checking GitHub…  
  BN: গিটহাবে খোঁজা হচ্ছে…  
  `update_ui_checking_github`
- EN: Not checked yet  
  BN: এখনো খোঁজা হয়নি  
  `update_ui_not_checked_yet`
- EN: Last checked %1$s  
  BN: সর্বশেষ খোঁজা হয়েছে %1$s  
  `update_ui_last_checked`
- EN: %1$s (build %2$s)  
  BN: %1$s (বিল্ড %2$s)  
  `update_ui_build`
- EN: Current version  
  BN: বর্তমান সংস্করণ  
  `update_ui_current_version`
- EN: Updates  
  BN: আপডেট  
  `update_ui_updates`
- EN: View  
  BN: দেখুন  
  `update_ui_view`
- EN: Downloading…  
  BN: ডাউনলোড হচ্ছে…  
  `update_ui_downloading`
- EN: Update available  
  BN: আপডেট পাওয়া যাচ্ছে  
  `update_ui_update_available`
- EN: Ready to install: %1$s  
  BN: ইনস্টলের জন্য প্রস্তুত: %1$s  
  `update_worker_ready_to_install`
- EN: Tap Update to download and install, or open Today for details.  
  BN: ডাউনলোড ও ইনস্টল করতে আপডেট চাপুন, অথবা বিস্তারিত জানতে নামাজ পাতা খুলুন।  
  `update_worker_tap_update_to_download_and`
- EN: Download verified. Tap Update to install.  
  BN: ডাউনলোড যাচাই হয়েছে। ইনস্টল করতে আপডেট চাপুন।  
  `update_worker_download_verified_tap_update_to`
- EN: Available updates and installation progress  
  BN: উপলব্ধ আপডেট ও ইনস্টলের অগ্রগতি  
  `update_worker_available_updates_and_installation`
- EN: App updates  
  BN: অ্যাপ আপডেট  
  `update_worker_app_updates`
- EN: This release has no valid SHA-256 checksum, so it can't be verified. Not installing.  
  BN: এই রিলিজে বৈধ SHA-256 চেকসাম নেই, তাই যাচাই করা যাচ্ছে না। ইনস্টল করা হচ্ছে না।  
  `update_no_checksum`

## backup

- EN: Database v%1$s · format v%2$s  
  BN: ডেটাবেস v%1$s · ফরম্যাট v%2$s  
  `backup_summary_version`
- EN: Date range: %1$s — %2$s  
  BN: তারিখের পরিসর: %1$s — %2$s  
  `backup_summary_range`
- EN: none  
  BN: নেই  
  `backup_summary_none`
- EN: prayer\_log  
  BN: নামাজের রেকর্ড  
  `backup_table_prayer_log`
- EN: qada\_debt  
  BN: কাযার বকেয়া  
  `backup_table_qada_debt`
- EN: qada\_entry  
  BN: কাযা আদায়ের রেকর্ড  
  `backup_table_qada_entry`
- EN: qada\_config  
  BN: কাযা সেটিংস  
  `backup_table_qada_config`
- EN: nafl\_item  
  BN: নফলের তালিকা  
  `backup_table_nafl_item`
- EN: nafl\_log  
  BN: নফলের রেকর্ড  
  `backup_table_nafl_log`
- EN: quran\_reminder  
  BN: কুরআন রিমাইন্ডার  
  `backup_table_quran_reminder`
- EN: Saved in %1$s location · on this phone.  
  BN: %1$sটি স্থানে সংরক্ষিত · এই ফোনে।  
  `backup_saved_one`
- EN: Saved in %1$s locations · this phone + chosen folder.  
  BN: %1$sটি স্থানে সংরক্ষিত · এই ফোন + নির্বাচিত ফোল্ডার।  
  `backup_saved_many`
- EN: Missing preferences  
  BN: সেটিংস পাওয়া যায়নি  
  `backup_codec_missing_preferences`
- EN: Orphan worship log  
  BN: অসংযুক্ত ইবাদতের রেকর্ড  
  `backup_codec_orphan_worship_log`
- EN: Duplicate %1$s record  
  BN: একই %1$s রেকর্ড একাধিকবার আছে  
  `backup_codec_duplicate_record`
- EN: Out of range %1$s.%2$s  
  BN: %1$s.%2$s সীমার বাইরে  
  `backup_codec_out_of_range`
- EN: Invalid %1$s.%2$s  
  BN: %1$s.%2$s অবৈধ  
  `backup_codec_invalid`
- EN: Invalid %1$s columns  
  BN: %1$s-এর কলাম অবৈধ  
  `backup_codec_invalid_columns`
- EN: Too many backup rows  
  BN: ব্যাকআপে অতিরিক্ত রেকর্ড আছে  
  `backup_codec_too_many_backup_rows`
- EN: Backup is missing a table  
  BN: ব্যাকআপে একটি টেবিল নেই  
  `backup_codec_backup_is_missing_a_table`
- EN: Unknown table  
  BN: অজানা টেবিল  
  `backup_codec_unknown_table`
- EN: Unsupported database version  
  BN: অসমর্থিত ডেটাবেস সংস্করণ  
  `backup_codec_unsupported_database_version`
- EN: Unsupported backup format version  
  BN: অসমর্থিত ব্যাকআপ ফরম্যাট সংস্করণ  
  `backup_codec_unsupported_backup_format_version`
- EN: Not a Prayer App backup  
  BN: এটি Prayer App-এর ব্যাকআপ নয়  
  `backup_codec_not_a_prayer_app_backup`
- EN: Backup exceeds 32 MB  
  BN: ব্যাকআপ ৩২ এমবির বেশি  
  `backup_codec_backup_exceeds_32_mb`
- EN: Phone snapshot saved; folder copy failed: %1$s  
  BN: ফোনে স্ন্যাপশট সংরক্ষিত; ফোল্ডারে কপি ব্যর্থ: %1$s  
  `backup_phone_snapshot_saved_folder_copy`
- EN: Could not restore coach settings  
  BN: পরামর্শকের সেটিংস ফিরিয়ে আনা যায়নি  
  `backup_could_not_restore_coach_settings`
- EN: Could not restore counter settings  
  BN: কাউন্টারের সেটিংস ফিরিয়ে আনা যায়নি  
  `backup_could_not_restore_counter_settings`
- EN: Choose a document folder  
  BN: একটি ডকুমেন্ট ফোল্ডার বেছে নিন  
  `backup_choose_a_document_folder`
- EN: Could not save backup status  
  BN: ব্যাকআপের অবস্থা সংরক্ষণ করা যায়নি  
  `backup_could_not_save_backup_status`
- EN: Folder unavailable. Choose the folder again.  
  BN: ফোল্ডারটি পাওয়া যাচ্ছে না। ফোল্ডারটি আবার বেছে নিন।  
  `backup_folder_unavailable_choose_the_folder`
- EN: Copy saved, but its receipt could not be recorded  
  BN: কপি সংরক্ষিত হয়েছে, কিন্তু তার তথ্য লেখা যায়নি  
  `backup_copy_saved_but_its_receipt`
- EN: Custom sound is too large for a JSON backup  
  BN: নিজস্ব শব্দটি JSON ব্যাকআপের জন্য অনেক বড়  
  `backup_custom_sound_is_too_large`
- EN: Chosen document folder  
  BN: নির্বাচিত ডকুমেন্ট ফোল্ডার  
  `backup_chosen_document_folder`
- EN: Cancel  
  BN: বাতিল  
  `backup_cancel`
- EN: Restore now  
  BN: এখনই ফিরিয়ে আনুন  
  `backup_restore_now`
- EN: Replace removes current data and settings, then restores this file. A safety snapshot is saved first.  
  BN: প্রতিস্থাপন করলে বর্তমান তথ্য ও সেটিংস মুছে এই ফাইল থেকে ফিরিয়ে আনা হবে। আগে একটি নিরাপত্তা স্ন্যাপশট সংরক্ষণ করা হয়।  
  `backup_replace_removes_current_data_and`
- EN: Merge keeps current settings, newer prayer marks and larger daily counts. Separate Qada events are combined without doubling identical entries.  
  BN: একত্র করলে বর্তমান সেটিংস, নতুন নামাজের চিহ্ন ও বড় দৈনিক গণনা রাখা হয়। আলাদা কাযা রেকর্ড যুক্ত হয়, একই রেকর্ড দুবার গণনা হয় না।  
  `backup_merge_keeps_current_settings_newer`
- EN: Replace  
  BN: প্রতিস্থাপন  
  `backup_replace`
- EN: Merge  
  BN: একত্র করুন  
  `backup_merge`
- EN: Widget appearance is included, but launcher placements and external ringtone permissions may need reconfiguration.  
  BN: উইজেটের চেহারা অন্তর্ভুক্ত আছে, তবে লঞ্চারে উইজেটের অবস্থান ও বাইরের রিংটোনের অনুমতি আবার ঠিক করতে হতে পারে।  
  `backup_widget_appearance_is_included_but`
- EN: Review backup  
  BN: ব্যাকআপ যাচাই করুন  
  `backup_review_backup`
- EN: Backups are unencrypted personal JSON files (up to 32 MB, including custom audio). Save them only to trusted storage. Android may delay scheduled work; cloud backup depends on device settings, network and quota. No Google Drive sign-in is required.  
  BN: ব্যাকআপ হলো এনক্রিপশনবিহীন ব্যক্তিগত JSON ফাইল (নিজস্ব অডিওসহ সর্বোচ্চ ৩২ এমবি)। শুধু বিশ্বস্ত জায়গায় সংরক্ষণ করুন। অ্যান্ড্রয়েড নির্ধারিত কাজ দেরিতে চালাতে পারে; ক্লাউড ব্যাকআপ ডিভাইসের সেটিংস, নেটওয়ার্ক ও কোটার ওপর নির্ভর করে। গুগল ড্রাইভে সাইন ইন লাগে না।  
  `backup_backups_are_unencrypted_personal_json`
- EN: Export copy  
  BN: কপি এক্সপোর্ট করুন  
  `backup_export_copy`
- EN: Restore  
  BN: ফিরিয়ে আনুন  
  `backup_restore`
- EN: No snapshots yet. Take one now, or Android will run the daily job when permitted.  
  BN: এখনো কোনো স্ন্যাপশট নেই। এখনই একটি নিন, অথবা অনুমতি পেলে অ্যান্ড্রয়েড দৈনিক কাজটি চালাবে।  
  `backup_no_snapshots_yet_take_one`
- EN: View %1$s saved phone snapshots  
  BN: ফোনে সংরক্ষিত %1$sটি স্ন্যাপশট দেখুন  
  `backup_view_saved_phone_snapshots`
- EN: Hide phone snapshots  
  BN: ফোনের স্ন্যাপশট লুকান  
  `backup_hide_phone_snapshots`
- EN: Restore from snapshot  
  BN: স্ন্যাপশট থেকে ফিরিয়ে আনুন  
  `backup_restore_from_snapshot`
- EN: Import backup  
  BN: ব্যাকআপ ইমপোর্ট করুন  
  `backup_import_backup`
- EN: Export backup  
  BN: ব্যাকআপ এক্সপোর্ট করুন  
  `backup_export_backup`
- EN: Last backup export / snapshot: %1$s  
  BN: সর্বশেষ ব্যাকআপ এক্সপোর্ট / স্ন্যাপশট: %1$s  
  `backup_last_backup_export_snapshot`
- EN: Recovery options  
  BN: পুনরুদ্ধারের উপায়  
  `backup_recovery_options`
- EN: Open device backup settings  
  BN: ডিভাইসের ব্যাকআপ সেটিংস খুলুন  
  `backup_open_device_backup_settings`
- EN: Android schedules cloud/device backup. This app cannot confirm its last successful upload. A local snapshot is not cloud confirmation.  
  BN: ক্লাউড/ডিভাইস ব্যাকআপ অ্যান্ড্রয়েড নির্ধারণ করে। সর্বশেষ সফল আপলোড এই অ্যাপ নিশ্চিত করতে পারে না। স্থানীয় স্ন্যাপশট ক্লাউডের নিশ্চয়তা নয়।  
  `backup_android_schedules_cloud_device_backup`
- EN: Not reported to this app  
  BN: এই অ্যাপকে জানানো হয় না  
  `backup_not_reported_to_this_app`
- EN: Last successful Android backup  
  BN: সর্বশেষ সফল অ্যান্ড্রয়েড ব্যাকআপ  
  `backup_last_successful_android_backup`
- EN: Android Auto Backup · Android managed  
  BN: অ্যান্ড্রয়েড অটো ব্যাকআপ · অ্যান্ড্রয়েড পরিচালিত  
  `backup_android_auto_backup_android_managed`
- EN: Working…  
  BN: কাজ চলছে…  
  `backup_working`
- EN: Saves on this phone + your chosen folder  
  BN: এই ফোন + আপনার নির্বাচিত ফোল্ডারে সংরক্ষণ করে  
  `backup_saves_on_this_phone_your`
- EN: Saves a verified copy on this phone  
  BN: এই ফোনে একটি যাচাইকৃত কপি সংরক্ষণ করে  
  `backup_saves_a_verified_copy_on`
- EN: Take snapshot now  
  BN: এখনই স্ন্যাপশট নিন  
  `backup_take_snapshot_now`
- EN: Disable folder auto-export  
  BN: ফোল্ডারে স্বয়ংক্রিয় এক্সপোর্ট বন্ধ করুন  
  `backup_disable_folder_auto_export`
- EN: Choose automatic export folder  
  BN: স্বয়ংক্রিয় এক্সপোর্টের ফোল্ডার বেছে নিন  
  `backup_choose_automatic_export_folder`
- EN: Folder copies survive uninstall. Grant access again after reinstalling.  
  BN: আনইনস্টলের পরও ফোল্ডারের কপি থেকে যায়। আবার ইনস্টলের পর নতুন করে অনুমতি দিন।  
  `backup_folder_copies_survive_uninstall_grant`
- EN: Copy failed: %1$s. Phone snapshots are kept. Re-select the folder to renew access.  
  BN: কপি ব্যর্থ হয়েছে: %1$s। ফোনের স্ন্যাপশট রাখা আছে। অনুমতি নবায়ন করতে ফোল্ডারটি আবার বেছে নিন।  
  `backup_copy_failed_phone_snapshots_are`
- EN: No verified folder copy recorded  
  BN: ফোল্ডারে কোনো যাচাইকৃত কপির তথ্য নেই  
  `backup_no_verified_folder_copy_recorded`
- EN: Last verified copy · %1$s  
  BN: সর্বশেষ যাচাইকৃত কপি · %1$s  
  `backup_last_verified_copy`
- EN: Not configured  
  BN: নির্ধারিত নয়  
  `backup_not_configured`
- EN: Your chosen folder  
  BN: আপনার নির্বাচিত ফোল্ডার  
  `backup_your_chosen_folder`
- EN: 7 daily snapshots plus recovery points before imports and database upgrades. Phone copies are removed on uninstall.  
  BN: ৭টি দৈনিক স্ন্যাপশট এবং ইমপোর্ট ও ডেটাবেস আপগ্রেডের আগের পুনরুদ্ধার পয়েন্ট। আনইনস্টল করলে ফোনের কপি মুছে যায়।  
  `backup_7_daily_snapshots_plus_recovery`
- EN: No local snapshot recorded yet  
  BN: এখনো কোনো স্থানীয় স্ন্যাপশট নেই  
  `backup_no_local_snapshot_recorded_yet`
- EN: Saved · %1$s  
  BN: সংরক্ষিত · %1$s  
  `backup_saved`
- EN: On this phone  
  BN: এই ফোনে  
  `backup_on_this_phone`
- EN: Your prayer logs, Qada, Nafl, counters and all app/widget settings are included. Streaks are recalculated from the logs.  
  BN: আপনার নামাজের রেকর্ড, কাযা, নফল, কাউন্টার এবং অ্যাপ ও উইজেটের সব সেটিংস অন্তর্ভুক্ত। ধারাবাহিকতা রেকর্ড থেকে আবার হিসাব করা হয়।  
  `backup_your_prayer_logs_qada_nafl`
- EN: Know what is saved. Know where.  
  BN: কী সংরক্ষিত, কোথায় সংরক্ষিত — জেনে নিন।  
  `backup_know_what_is_saved_know`
- EN: Back  
  BN: ফিরে যান  
  `backup_back`
- EN: Backup & restore  
  BN: ব্যাকআপ ও পুনরুদ্ধার  
  `backup_backup_restore`
- EN: Not yet recorded  
  BN: এখনো রেকর্ড হয়নি  
  `backup_not_yet_recorded`
- EN: Folder copy could not be verified; the phone snapshot is safe  
  BN: ফোল্ডারের কপি যাচাই করা যায়নি; ফোনের স্ন্যাপশট নিরাপদ আছে  
  `backup_snapshots_folder_copy_could_not_be`
- EN: Could not verify the folder copy  
  BN: ফোল্ডারের কপি যাচাই করা যায়নি  
  `backup_snapshots_could_not_verify_the_folder`
- EN: Folder copy is too large  
  BN: ফোল্ডারের কপি অনেক বড়  
  `backup_snapshots_folder_copy_is_too_large`
- EN: Could not write backup folder  
  BN: ব্যাকআপ ফোল্ডারে লেখা যায়নি  
  `backup_snapshots_could_not_write_backup_folder`
- EN: Could not create backup in selected folder  
  BN: নির্বাচিত ফোল্ডারে ব্যাকআপ তৈরি করা যায়নি  
  `backup_snapshots_could_not_create_backup_in`
- EN: Snapshot saved, but its status could not be recorded  
  BN: স্ন্যাপশট সংরক্ষিত হয়েছে, কিন্তু তার অবস্থা লেখা যায়নি  
  `backup_snapshots_snapshot_saved_but_its_status`
- EN: Backup could not be verified on disk  
  BN: ডিস্কে ব্যাকআপ যাচাই করা যায়নি  
  `backup_snapshots_backup_could_not_be_verified`
- EN: Backup storage unavailable  
  BN: ব্যাকআপের স্টোরেজ পাওয়া যাচ্ছে না  
  `backup_snapshots_backup_storage_unavailable`
- EN: Folder auto-export disabled. Phone snapshots remain enabled.  
  BN: ফোল্ডারে স্বয়ংক্রিয় এক্সপোর্ট বন্ধ হয়েছে। ফোনের স্ন্যাপশট চালু থাকবে।  
  `backup_folder_auto_export_disabled_phone`
- EN: Saving and verifying both copies…  
  BN: দুটি কপি সংরক্ষণ ও যাচাই হচ্ছে…  
  `backup_saving_and_verifying_both_copies`
- EN: Disabling folder export…  
  BN: ফোল্ডার এক্সপোর্ট বন্ধ হচ্ছে…  
  `backup_disabling_folder_export`
- EN: Saving and verifying snapshot…  
  BN: স্ন্যাপশট সংরক্ষণ ও যাচাই হচ্ছে…  
  `backup_saving_and_verifying_snapshot`
- EN: Saved in 1 location · on this phone. Folder copy failed: %1$s  
  BN: ১টি স্থানে সংরক্ষিত · এই ফোনে। ফোল্ডারে কপি ব্যর্থ: %1$s  
  `backup_saved_in_1_location_on`
- EN: Data restored; alarms rescheduled and widgets refreshed.  
  BN: তথ্য ফিরিয়ে আনা হয়েছে; অ্যালার্ম আবার নির্ধারিত ও উইজেট রিফ্রেশ হয়েছে।  
  `backup_data_restored_alarms_rescheduled_and`
- EN: Data restored. Some reminders/widgets need a refresh; open their settings.  
  BN: তথ্য ফিরিয়ে আনা হয়েছে। কিছু রিমাইন্ডার/উইজেট রিফ্রেশ করা দরকার; সেগুলোর সেটিংস খুলুন।  
  `backup_data_restored_some_reminders_widgets`
- EN: Select a backup first  
  BN: আগে একটি ব্যাকআপ বেছে নিন  
  `backup_select_a_backup_first`
- EN: Saving recovery point and restoring…  
  BN: পুনরুদ্ধার পয়েন্ট সংরক্ষণ করে ফিরিয়ে আনা হচ্ছে…  
  `backup_saving_recovery_point_and_restoring`
- EN: Cannot read selected document  
  BN: নির্বাচিত ডকুমেন্ট পড়া যাচ্ছে না  
  `backup_cannot_read_selected_document`
- EN: Reading and validating backup…  
  BN: ব্যাকআপ পড়া ও যাচাই হচ্ছে…  
  `backup_reading_and_validating_backup`
- EN: Backup exported successfully. Keep this personal file somewhere safe.  
  BN: ব্যাকআপ সফলভাবে এক্সপোর্ট হয়েছে। এই ব্যক্তিগত ফাইলটি নিরাপদ জায়গায় রাখুন।  
  `backup_backup_exported_successfully_keep_this`
- EN: Cannot write selected document  
  BN: নির্বাচিত ডকুমেন্টে লেখা যাচ্ছে না  
  `backup_cannot_write_selected_document`
- EN: Exporting backup…  
  BN: ব্যাকআপ এক্সপোর্ট হচ্ছে…  
  `backup_exporting_backup`
- EN: Could not open document picker: %1$s  
  BN: ডকুমেন্ট বাছাইয়ের উইন্ডো খোলা যায়নি: %1$s  
  `backup_could_not_open_document_picker`
- EN: Backup operation failed: %1$s  
  BN: ব্যাকআপের কাজ ব্যর্থ হয়েছে: %1$s  
  `backup_backup_operation_failed`
- EN: please try again  
  BN: আবার চেষ্টা করুন  
  `backup_please_try_again`
- EN: Invalid widget style  
  BN: উইজেটের স্টাইল অবৈধ  
  `backup_invalid_widget_style`
- EN: Invalid custom sound name  
  BN: নিজস্ব শব্দের নাম অবৈধ  
  `backup_invalid_sound_name`

## city

- EN: Near %1$s  
  BN: %1$s এলাকার কাছে  
  `city_near`
- EN: Sharjah  
  BN: শারজাহ  
  `city_sharjah`
- EN: Use these coordinates  
  BN: এই স্থানাঙ্ক ব্যবহার করুন  
  `city_search_use_these_coordinates`
- EN: Longitude  
  BN: দ্রাঘিমাংশ  
  `city_search_longitude`
- EN: Latitude  
  BN: অক্ষাংশ  
  `city_search_latitude`
- EN: Selected  
  BN: নির্বাচিত  
  `city_search_selected`
- EN: No city found. Try another spelling or enter coordinates below.  
  BN: কোনো শহর পাওয়া যায়নি। অন্য বানানে চেষ্টা করুন বা নিচে স্থানাঙ্ক দিন।  
  `city_search_no_city_found_try_another`
- EN: City list unavailable. Use Automatic location or enter coordinates below.  
  BN: শহরের তালিকা পাওয়া যাচ্ছে না। স্বয়ংক্রিয় অবস্থান ব্যবহার করুন বা নিচে স্থানাঙ্ক দিন।  
  `city_search_city_list_unavailable_use_automatic`
- EN: e.g. Sylhet, or "Springfield, US"  
  BN: ইংরেজিতে লিখুন, যেমন Sylhet বা "Springfield, US"  
  `city_search_e_g_sylhet_or_springfield`
- EN: Search cities worldwide  
  BN: বিশ্বের শহর খুঁজুন  
  `city_search_search_cities_worldwide`

## tasbih

- EN: %1$s / %2$s · Target reached ✓  
  BN: %1$s / %2$s · লক্ষ্য পূরণ হয়েছে ✓  
  `tasbih_target_reached`
- EN: %1$s / %2$s · daily target  
  BN: %1$s / %2$s · দৈনিক লক্ষ্য  
  `tasbih_daily_target`
- EN: %1$s · daily total  
  BN: %1$s · দিনের মোট  
  `tasbih_daily_total`
- EN: Both volume keys add one while this screen is open. Targets give a distinct vibration. Counts are stored on your device, per day.  
  BN: এই স্ক্রিন খোলা থাকলে দুটি ভলিউম বাটনই এক যোগ করে। লক্ষ্য পূরণে আলাদা কম্পন হয়। গণনা প্রতিদিনের হিসেবে আপনার ডিভাইসে সংরক্ষিত থাকে।  
  `tasbih_activity_both_volume_keys_add_one`
- EN: Count with volume keys  
  BN: ভলিউম বাটন দিয়ে গুনুন  
  `tasbih_activity_count_with_volume_keys`
- EN: Tap haptics  
  BN: ট্যাপে কম্পন  
  `tasbih_activity_tap_haptics`
- EN: Switch counter  
  BN: কাউন্টার বদলান  
  `tasbih_activity_switch_counter`
- EN: Confirm reset  
  BN: রিসেট নিশ্চিত করুন  
  `tasbih_activity_confirm_reset`
- EN: Remove %1$s taps from this session? Daily history is otherwise kept.  
  BN: এই সেশনের %1$sটি ট্যাপ মুছবেন? বাকি দৈনিক ইতিহাস থেকে যাবে।  
  `tasbih_activity_remove_taps_from_this_session`
- EN: Session: %1$s · Reset removes only this session's net taps, not widget taps or earlier counts. A new session starts after closing this screen or restarting the process.  
  BN: সেশন: %1$s · রিসেট শুধু এই সেশনের ট্যাপ মোছে, উইজেটের ট্যাপ বা আগের গণনা নয়। এই স্ক্রিন বন্ধ করলে বা অ্যাপ আবার চালু হলে নতুন সেশন শুরু হয়।  
  `tasbih_activity_session_reset_removes_only_this`
- EN: Reset session  
  BN: সেশন রিসেট  
  `tasbih_activity_reset_session`
- EN: Undo / −1  
  BN: ফিরিয়ে নিন / −১  
  `tasbih_activity_undo_1`
- EN: No daily target · every tap is saved.  
  BN: দৈনিক লক্ষ্য নেই · প্রতিটি ট্যাপ সংরক্ষিত হয়।  
  `tasbih_activity_no_daily_target_every_tap`
- EN: Each lap = %1$s. Your daily total keeps growing after the target.  
  BN: প্রতি চক্র = %1$s। লক্ষ্য পূরণের পরও দিনের মোট বাড়তে থাকে।  
  `tasbih_activity_each_lap_your_daily_total`
- EN: TAP +1  
  BN: ট্যাপ +১  
  `tasbih_activity_tap_1`
- EN: Free count  
  BN: মুক্ত গণনা  
  `tasbih_activity_free_count`
- EN: of %1$s  
  BN: %1$s-এর মধ্যে  
  `tasbih_activity_of`
- EN: ×%1$s complete  
  BN: ×%1$s সম্পন্ন  
  `tasbih_activity_complete`
- EN: Count %1$s, %2$s today. Tap to add one  
  BN: %1$s গুনুন, আজ %2$s। এক যোগ করতে ট্যাপ করুন  
  `tasbih_activity_count_today_tap_to_add`
- EN: No enabled counters. Add or enable a counter in Streaks → Nafl → Customize worship.  
  BN: কোনো চালু কাউন্টার নেই। ধারাবাহিকতা → নফল → ইবাদতের তালিকা সাজান থেকে কাউন্টার যোগ বা চালু করুন।  
  `tasbih_activity_no_enabled_counters_add_or`
- EN: Loading counters…  
  BN: কাউন্টার লোড হচ্ছে…  
  `tasbih_activity_loading_counters`
- EN: Tasbih  
  BN: তাসবিহ  
  `tasbih_activity_tasbih`
- EN: Could not load counters. Reopen this screen to retry; saved counts are unchanged.  
  BN: কাউন্টার লোড করা যায়নি। আবার চেষ্টা করতে এই স্ক্রিনটি পুনরায় খুলুন; সংরক্ষিত গণনা অপরিবর্তিত আছে।  
  `tasbih_could_not_load_counters_reopen`

## iqamah

- EN: Iqamah %1$s  
  BN: ইকামত %1$s  
  `iqamah_value`
- EN: (+1 day)  
  BN: (+১ দিন)  
  `iqamah_next_day`
- EN: Fixed iqamah times before adhan are skipped (Isha may roll to the next day). Full alarms use the ALARM stream and Android's alarm-clock scheduling; notification permission, battery and exact-alarm settings still apply.  
  BN: আযানের আগের নির্দিষ্ট ইকামতের সময় বাদ দেওয়া হয় (এশা পরের দিনে যেতে পারে)। পূর্ণ অ্যালার্ম অ্যালার্ম চ্যানেল ও অ্যান্ড্রয়েডের অ্যালার্ম ঘড়ির সময়সূচি ব্যবহার করে; নোটিফিকেশনের অনুমতি, ব্যাটারি ও নির্দিষ্ট অ্যালার্মের সেটিংস প্রযোজ্য থাকে।  
  `iqamah_fixed_iqamah_times_before_adhan`
- EN: Lock-screen Stop button, like the adhan alarm  
  BN: আযান অ্যালার্মের মতো লক স্ক্রিনে থামানোর বাটন  
  `iqamah_lock_screen_stop_button_like`
- EN: Full-screen alarm  
  BN: পূর্ণ স্ক্রিন অ্যালার্ম  
  `iqamah_full_screen_alarm`
- EN: Loop until Stop or the time limit  
  BN: থামানো বা সময়সীমা পর্যন্ত বারবার বাজবে  
  `iqamah_loop_until_stop_or_the`
- EN: Repeat sound  
  BN: শব্দ পুনরাবৃত্তি  
  `iqamah_repeat_sound`
- EN: %1$s s  
  BN: %1$s সেকেন্ড  
  `iqamah_s`
- EN: Stop after  
  BN: থামার সময়সীমা  
  `iqamah_stop_after`
- EN: Volume  
  BN: ভলিউম  
  `iqamah_volume`
- EN: Plays on the alarm stream at the volume below  
  BN: নিচের ভলিউমে অ্যালার্ম চ্যানেলে বাজে  
  `iqamah_plays_on_the_alarm_stream`
- EN: Preview iqamah alarm  
  BN: ইকামত অ্যালার্ম শুনুন  
  `iqamah_preview_iqamah_alarm`
- EN: Stop preview  
  BN: নমুনা থামান  
  `iqamah_stop_preview`
- EN: Pick any system sound  
  BN: যেকোনো সিস্টেম শব্দ বেছে নিন  
  `iqamah_pick_any_system_sound`
- EN: Ringtone / alarm…  
  BN: রিংটোন / অ্যালার্ম…  
  `iqamah_ringtone_alarm`
- EN: Iqamah alarm sound  
  BN: ইকামত অ্যালার্মের শব্দ  
  `iqamah_iqamah_alarm_sound`
- EN: Quiet notification  
  BN: শান্ত নোটিফিকেশন  
  `iqamah_quiet_notification`
- EN: Alarm volume  
  BN: অ্যালার্ম ভলিউম  
  `iqamah_alarm_volume`
- EN: Full alarm sound  
  BN: পূর্ণ অ্যালার্মের শব্দ  
  `iqamah_full_alarm_sound`
- EN: Custom minutes before  
  BN: নিজের মতো মিনিট দিন  
  `iqamah_custom_minutes_before`
- EN: Separate Friday opt-in  
  BN: শুক্রবারের জন্য আলাদাভাবে চালু করুন  
  `iqamah_separate_friday_opt_in`
- EN: Before-Jumu'ah alarm  
  BN: জুমআর আগের অ্যালার্ম  
  `iqamah_before_jumu_ah_alarm`
- EN: Fixed clock time · AM / PM  
  BN: নির্দিষ্ট সময় · এএম / পিএম  
  `iqamah_fixed_clock_time_am_pm`
- EN: Jumu'ah at %1$s  
  BN: জুমআ %1$s-এ  
  `iqamah_jumu_ah_at`
- EN: %1$s min  
  BN: %1$s মিনিট  
  `iqamah_min`
- EN: After Dhuhr adhan  
  BN: যোহরের আযানের পরে  
  `iqamah_after_dhuhr_adhan`
- EN: Clock time or minutes after Dhuhr adhan  
  BN: ঘড়ির সময় অথবা যোহরের আযানের কত মিনিট পরে  
  `iqamah_clock_time_or_minutes_after`
- EN: Fixed Jumu'ah time  
  BN: জুমআর নির্দিষ্ট সময়  
  `iqamah_fixed_jumu_ah_time`
- EN: Replaces Friday Dhuhr iqamah only  
  BN: শুধু শুক্রবারের যোহরের ইকামতের বদলে  
  `iqamah_replaces_friday_dhuhr_iqamah_only`
- EN: Jumu'ah override  
  BN: জুমআর আলাদা সময়  
  `iqamah_jumu_ah_override`
- EN: Friday Jumu'ah (optional)  
  BN: শুক্রবারের জুমআ (ঐচ্ছিক)  
  `iqamah_friday_jumu_ah_optional`
- EN: Quiet notification · uses notification volume  
  BN: শান্ত নোটিফিকেশন · নোটিফিকেশনের ভলিউম ব্যবহার করে  
  `iqamah_quiet_notification_uses_notification_volu`
- EN: Alarm volume · plays the iqamah sound below until stopped  
  BN: অ্যালার্ম ভলিউম · না থামানো পর্যন্ত নিচের ইকামতের শব্দ বাজে  
  `iqamah_alarm_volume_plays_the_iqamah`
- EN: Off by default · separate from the prayer-start adhan  
  BN: ডিফল্টভাবে বন্ধ · ওয়াক্ত শুরুর আযান থেকে আলাদা  
  `iqamah_off_by_default_separate_from`
- EN: Today: iqamah %1$s%2$s  
  BN: আজ: ইকামত %1$s%2$s  
  `iqamah_today_iqamah`
- EN: Today: iqamah %1$s%2$s · alarm %3$s  
  BN: আজ: ইকামত %1$s%2$s · অ্যালার্ম %3$s  
  `iqamah_today_iqamah_alarm`
- EN: Time is before adhan today: no iqamah alarm will fire.  
  BN: আজ সময়টি আযানের আগে পড়েছে: কোনো ইকামত অ্যালার্ম বাজবে না।  
  `iqamah_time_is_before_adhan_today`
- EN: After adhan  
  BN: আযানের পরে  
  `iqamah_after_adhan`
- EN: Tap to set · AM / PM  
  BN: নির্ধারণ করতে ট্যাপ করুন · এএম / পিএম  
  `iqamah_tap_to_set_am_pm`
- EN: Minutes after adhan  
  BN: আযানের কত মিনিট পরে  
  `iqamah_minutes_after_adhan`
- EN: Fixed clock time  
  BN: নির্দিষ্ট ঘড়ির সময়  
  `iqamah_fixed_clock_time`
- EN: Two separate alerts per prayer: the adhan alarm at prayer start (Settings › Notifications) and an optional before-iqamah alarm here. Iqamah times follow the adjusted start time from Settings › Calculation.  
  BN: প্রতি নামাজে দুটি আলাদা সতর্কতা: ওয়াক্ত শুরুতে আযান অ্যালার্ম (সেটিংস › নোটিফিকেশন) এবং এখানে ঐচ্ছিক ইকামতের আগের অ্যালার্ম। ইকামতের সময় সেটিংস › হিসাব পদ্ধতির সমন্বিত শুরুর সময় অনুসরণ করে।  
  `iqamah_two_separate_alerts_per_prayer`
- EN: Display on Times / Today; does not enable alarms  
  BN: সময়সূচি ও নামাজ পাতায় দেখায়; অ্যালার্ম চালু করে না  
  `iqamah_display_on_times_today_does`
- EN: Show iqamah times  
  BN: ইকামতের সময় দেখান  
  `iqamah_show_iqamah_times`
- EN: At iqamah  
  BN: ইকামতের ঠিক সময়ে  
  `iqamah_at_iqamah`
- EN: %1$s min before  
  BN: %1$s মিনিট আগে  
  `iqamah_min_before`

## settings

- EN: %1$s (auto)  
  BN: %1$s (স্বয়ংক্রিয়)  
  `settings_city_auto`
- EN: Invalid iqamah sound  
  BN: ইকামতের শব্দ অবৈধ  
  `settings_invalid_iqamah_sound`
- EN: Invalid iqamah play limit  
  BN: ইকামতের শব্দের সময়সীমা অবৈধ  
  `settings_invalid_iqamah_play_limit`
- EN: Invalid iqamah volume  
  BN: ইকামতের ভলিউম অবৈধ  
  `settings_invalid_iqamah_volume`
- EN: Invalid language  
  BN: ভাষা অবৈধ  
  `settings_invalid_language`
- EN: Invalid fixed start time  
  BN: নির্দিষ্ট শুরুর সময় অবৈধ  
  `settings_invalid_fixed_start_time`
- EN: Invalid start adjustment  
  BN: শুরুর সময়ের সমন্বয় অবৈধ  
  `settings_invalid_start_adjustment`
- EN: Invalid summary time  
  BN: সারাংশের সময় অবৈধ  
  `settings_invalid_summary_time`
- EN: Invalid settings type: %1$s  
  BN: সেটিংসের ধরন অবৈধ: %1$s  
  `settings_invalid_settings_type`
- EN: Prayer App %1$s  
  BN: Prayer App %1$s  
  `settings_prayer_app`
- EN: Themes, transparency, sizes, spacing  
  BN: থিম, স্বচ্ছতা, আকার, ফাঁকা জায়গা  
  `settings_themes_transparency_sizes_spacing`
- EN: Widget studio  
  BN: উইজেট স্টুডিও  
  `settings_widget_studio`
- EN: Widgets  
  BN: উইজেট  
  `settings_widgets`
- EN: About, updates, onboarding, reset  
  BN: পরিচিতি, আপডেট, প্রাথমিক সেটআপ, রিসেট  
  `settings_about_updates_onboarding_reset`
- EN: Export, import and automatic snapshots  
  BN: এক্সপোর্ট, ইমপোর্ট ও স্বয়ংক্রিয় স্ন্যাপশট  
  `settings_export_import_and_automatic_snapshots`
- EN: System  
  BN: সিস্টেম  
  `settings_system`
- EN: Device  
  BN: ডিভাইস  
  `settings_device`
- EN: Iqama  
  BN: ইকামত  
  `settings_iqama`
- EN: 24-hour, hijri, abbreviations, count-up  
  BN: ২৪ ঘণ্টা, হিজরি তারিখ, সংক্ষিপ্ত নাম, অতিবাহিত সময়  
  `settings_24_hour_hijri_abbreviations_count`
- EN: Per-prayer mode, full-screen, snooze, reminders  
  BN: প্রতি নামাজের ধরন, পূর্ণ স্ক্রিন, পরে বাজানো, রিমাইন্ডার  
  `settings_per_prayer_mode_full_screen`
- EN: Prayer alerts & adhan  
  BN: নামাজের সতর্কতা ও আযান  
  `settings_prayer_alerts_adhan`
- EN: Notification  
  BN: নোটিফিকেশন  
  `settings_notification`
- EN: Location unavailable – try again outdoors or pick a city  
  BN: অবস্থান পাওয়া যাচ্ছে না – বাইরে গিয়ে আবার চেষ্টা করুন বা একটি শহর বেছে নিন  
  `settings_location_unavailable_try_again_outdoors`
- EN: Location permission not granted  
  BN: অবস্থানের অনুমতি দেওয়া হয়নি  
  `settings_location_permission_not_granted`
- EN: Location unchanged  
  BN: অবস্থান অপরিবর্তিত  
  `settings_location_unchanged`
- EN: Location set to %1$s  
  BN: অবস্থান নির্ধারিত হয়েছে: %1$s  
  `settings_location_set_to`
- EN: Could not read that audio file  
  BN: অডিও ফাইলটি পড়া যায়নি  
  `settings_could_not_read_that_audio`
- EN: Could not read settings  
  BN: সেটিংস পড়া যায়নি  
  `settings_could_not_read_settings`

## adhan

- EN: Dua after the adhan  
  BN: আযানের পরের দোয়া  
  `adhan_service_dua_after_the_adhan`
- EN: Iqamah – %1$s  
  BN: ইকামত – %1$s  
  `adhan_service_iqamah`
- EN: Iqamah in %1$s min  
  BN: %1$s মিনিট পর ইকামত  
  `adhan_service_iqamah_in_min`
- EN: Iqamah is starting  
  BN: ইকামত শুরু হচ্ছে  
  `adhan_service_iqamah_is_starting`
- EN: Snooze %1$s min  
  BN: %1$s মিনিট পরে  
  `adhan_service_snooze_min`
- EN: Stop  
  BN: থামান  
  `adhan_service_stop`
- EN: It's time for prayer  
  BN: নামাজের সময় হয়েছে  
  `adhan_service_it_s_time_for_prayer`
- EN: Playing selected sound  
  BN: নির্বাচিত শব্দ বাজছে  
  `adhan_service_playing_selected_sound`
- EN: Adhan  
  BN: আযান  
  `adhan_service_adhan`
- EN: Iqamah – %1$s · %2$s  
  BN: ইকামত – %1$s · %2$s  
  `adhan_service_iqamah_2`
- EN: Sound preview  
  BN: শব্দের নমুনা  
  `adhan_service_sound_preview`
- EN: Iqamah alarm preview  
  BN: ইকামত অ্যালার্মের নমুনা  
  `adhan_service_iqamah_alarm_preview`

## alarm

- EN: Snooze  
  BN: পরে বাজান  
  `alarm_activity_snooze`
- EN: Iqamah is coming up  
  BN: ইকামতের সময় ঘনিয়ে এসেছে  
  `alarm_activity_iqamah_is_coming_up`
- EN: Prayer  
  BN: নামাজ  
  `alarm_activity_prayer`
- EN: Iqamah – %1$s in %2$s min  
  BN: ইকামত – %1$s, %2$s মিনিট পর  
  `alarm_receiver_iqamah_in_min`
- EN: Iqamah – %1$s now  
  BN: ইকামত – এখন %1$s  
  `alarm_receiver_iqamah_now`
- EN: Prayed ✓  
  BN: আদায় করেছি ✓  
  `alarm_receiver_prayed`
- EN: It's time for %1$s  
  BN: %1$s — সময় হয়েছে  
  `alarm_receiver_it_s_time_for`
- EN: Iqama in %1$s min  
  BN: %1$s মিনিট পর ইকামত  
  `alarm_receiver_iqama_in_min`
- EN: Iqama countdown – %1$s  
  BN: ইকামতের কাউন্টডাউন – %1$s  
  `alarm_receiver_iqama_countdown`
- EN: Iqamah at %1$s  
  BN: ইকামত %1$s-এ  
  `alarm_receiver_iqamah_at`
- EN: %1$s at %2$s  
  BN: %1$s শুরু হবে %2$s-এ  
  `alarm_receiver_at`
- EN: %1$s in %2$s min  
  BN: %2$s মিনিট পর %1$s  
  `alarm_receiver_in_min`

## notifications

- EN: Shown while the before-iqamah alarm plays, and used as a loud fallback.  
  BN: ইকামতের আগের অ্যালার্ম বাজার সময় দেখানো হয় এবং বিকল্প জোরালো সতর্কতা হিসেবে ব্যবহৃত হয়।  
  `notifications_shown_while_the_before_iqamah`
- EN: Before-iqamah alarm  
  BN: ইকামতের আগের অ্যালার্ম  
  `notifications_before_iqamah_alarm`
- EN: Iqama countdown  
  BN: ইকামতের কাউন্টডাউন  
  `notifications_iqama_countdown`
- EN: Pre-prayer reminders  
  BN: নামাজের আগের রিমাইন্ডার  
  `notifications_pre_prayer_reminders`
- EN: Prayer time (silent)  
  BN: নামাজের সময় (নীরব)  
  `notifications_prayer_time_silent`
- EN: Prayer time (beep)  
  BN: নামাজের সময় (বিপ)  
  `notifications_prayer_time_beep`
- EN: Shown while the adhan plays. Sound is played by the app, not the channel.  
  BN: আযান বাজার সময় দেখানো হয়। শব্দ অ্যাপ নিজে বাজায়, চ্যানেল নয়।  
  `notifications_shown_while_the_adhan_plays`
- EN: Adhan (playing)  
  BN: আযান (বাজছে)  
  `notifications_adhan_playing`

## stats

- EN: %1$s prayers were late. Try setting adhan reminders.  
  BN: %1$sটি নামাজ দেরিতে হয়েছে। আযানের রিমাইন্ডার দিয়ে দেখুন।  
  `stats_prayers_were_late_try_setting`
- EN: Same completion as last %1$s.  
  BN: গত %1$s-এর মতোই আদায় হয়েছে।  
  `stats_same_completion_as_last`
- EN: Down %1$s points from last %2$s.  
  BN: গত %2$s-এর চেয়ে %1$s পয়েন্ট কম।  
  `stats_down_points_from_last`
- EN: Up %1$s points from last %2$s. Keep going!  
  BN: গত %2$s-এর চেয়ে %1$s পয়েন্ট বেশি। চালিয়ে যান!  
  `stats_up_points_from_last_keep`
- EN: %1$s is your most punctual prayer (%2$s%% on time).  
  BN: %1$s আপনার সবচেয়ে সময়নিষ্ঠ নামাজ (%2$s%% সময়মতো)।  
  `stats_is_your_most_punctual_prayer`
- EN: No missed prayers this %1$s. MashaAllah!  
  BN: এই %1$s-এ কোনো নামাজ ছোটেনি। মাশাআল্লাহ!  
  `stats_no_missed_prayers_this_mashaallah`
- EN: You miss %1$s most often (%2$s times this %3$s).  
  BN: %1$s সবচেয়ে বেশি ছুটে যায় (এই %3$s-এ %2$s বার)।  
  `stats_you_miss_most_often_times`

## onboarding

- EN: Not allowed  
  BN: অনুমতি নেই  
  `onboarding_not_allowed`
- EN: Allowed  
  BN: অনুমতি আছে  
  `onboarding_allowed`
- EN: Start  
  BN: শুরু করুন  
  `onboarding_start`
- EN: Next  
  BN: পরবর্তী  
  `onboarding_next`
- EN: Skip setup  
  BN: সেটআপ এড়িয়ে যান  
  `onboarding_skip_setup`
- EN: Skip  
  BN: এড়িয়ে যান  
  `onboarding_skip`
- EN: Mark prayers from the Prayers tab or the tracker widget to build your streak.  
  BN: ধারাবাহিকতা গড়তে নামাজ ট্যাব বা ট্র্যাকার উইজেট থেকে নামাজ চিহ্নিত করুন।  
  `onboarding_mark_prayers_from_the_prayers`
- EN: Add a widget: long-press your home screen → Widgets → Prayer App. There are six styles, each fully customisable – or open Settings → Widget studio.  
  BN: উইজেট যোগ করুন: হোম স্ক্রিনে চেপে ধরুন → উইজেট → Prayer App। ছয়টি ধরন আছে, প্রতিটি পুরোপুরি সাজানো যায় – অথবা সেটিংস → উইজেট স্টুডিও খুলুন।  
  `onboarding_add_a_widget_long_press`
- EN: You're all set  
  BN: সব প্রস্তুত  
  `onboarding_you_re_all_set`
- EN: Show an alarm screen over the lock screen  
  BN: লক স্ক্রিনের ওপর অ্যালার্ম স্ক্রিন দেখান  
  `onboarding_show_an_alarm_screen_over`
- EN: Full-screen adhan  
  BN: পূর্ণ স্ক্রিন আযান  
  `onboarding_full_screen_adhan`
- EN: Recommended – tap to allow  
  BN: প্রস্তাবিত – অনুমতি দিতে ট্যাপ করুন  
  `onboarding_recommended_tap_to_allow`
- EN: Battery: unrestricted  
  BN: ব্যাটারি: কোনো সীমাবদ্ধতা নেই  
  `onboarding_battery_unrestricted`
- EN: Tap to allow  
  BN: অনুমতি দিতে ট্যাপ করুন  
  `onboarding_tap_to_allow`
- EN: Alarms & reminders  
  BN: অ্যালার্ম ও রিমাইন্ডার  
  `onboarding_alarms_reminders`
- EN: Android can delay alarms to save battery. These keep the adhan exactly on time. You can change them later in Settings → System.  
  BN: ব্যাটারি বাঁচাতে অ্যান্ড্রয়েড অ্যালার্ম দেরি করাতে পারে। এগুলো চালু থাকলে আযান ঠিক সময়ে বাজে। পরে সেটিংস → সিস্টেম থেকে বদলাতে পারবেন।  
  `onboarding_android_can_delay_alarms_to`
- EN: Adhan on time  
  BN: সময়মতো আযান  
  `onboarding_adhan_on_time`
- EN: Allow notifications  
  BN: নোটিফিকেশনের অনুমতি দিন  
  `onboarding_allow_notifications`
- EN: Notifications  
  BN: নোটিফিকেশন  
  `onboarding_notifications`
- EN: Allow notifications so the app can announce each prayer and play the adhan.  
  BN: নোটিফিকেশনের অনুমতি দিন, যাতে অ্যাপ প্রতিটি নামাজের সময় জানাতে ও আযান বাজাতে পারে।  
  `onboarding_allow_notifications_so_the_app`
- EN: Prayer notifications  
  BN: নামাজের নোটিফিকেশন  
  `onboarding_prayer_notifications`
- EN: You can also enter coordinates in Settings → Location.  
  BN: সেটিংস → অবস্থান-এ স্থানাঙ্কও দিতে পারেন।  
  `onboarding_you_can_also_enter_coordinates`
- EN: Or pick a city  
  BN: অথবা একটি শহর বেছে নিন  
  `onboarding_or_pick_a_city`
- EN: Use my location  
  BN: আমার অবস্থান ব্যবহার করুন  
  `onboarding_use_my_location`
- EN: Manual  
  BN: নিজে নির্ধারিত  
  `onboarding_manual`
- EN: Automatic  
  BN: স্বয়ংক্রিয়  
  `onboarding_automatic`
- EN: Current: %1$s  
  BN: বর্তমান: %1$s  
  `onboarding_current`
- EN: Prayer times depend on where you are. Using your location is most accurate; it stays on this phone.  
  BN: নামাজের সময় আপনার অবস্থানের ওপর নির্ভর করে। আপনার অবস্থান ব্যবহার করা সবচেয়ে নির্ভুল; এটি এই ফোনেই থাকে।  
  `onboarding_prayer_times_depend_on_where`
- EN: Your location  
  BN: আপনার অবস্থান  
  `onboarding_your_location`
- EN: Let's set it up – it takes under a minute.  
  BN: চলুন সেটআপ করি – এক মিনিটেরও কম লাগবে।  
  `onboarding_let_s_set_it_up`
- EN: Accurate prayer times that work offline, the adhan with your choice of sound, home-screen widgets, and a gentle prayer tracker.  
  BN: ইন্টারনেট ছাড়াই নির্ভুল নামাজের সময়, আপনার পছন্দের শব্দে আযান, হোম স্ক্রিন উইজেট এবং একটি সহজ নামাজ ট্র্যাকার।  
  `onboarding_accurate_prayer_times_that_work`
- EN: Assalamu alaikum  
  BN: আসসালামু আলাইকুম  
  `onboarding_assalamu_alaikum`
- EN: Permission denied – pick your city below  
  BN: অনুমতি দেওয়া হয়নি – নিচে আপনার শহর বেছে নিন  
  `onboarding_permission_denied_pick_your_city`

## notification

- EN: %1$s min %2$s s  
  BN: %1$s মিনিট %2$s সেকেন্ড  
  `notification_min_s`
- EN: The adhan is played by a foreground service, so the full recording plays (up to the maximum time), not a short notification clip. Preview is limited to 30 seconds.  
  BN: আযান একটি ফোরগ্রাউন্ড সার্ভিসের মাধ্যমে বাজে, তাই ছোট নোটিফিকেশন ক্লিপ নয়, পুরো রেকর্ডিং বাজে (সর্বোচ্চ সময় পর্যন্ত)। নমুনা ৩০ সেকেন্ডে সীমিত।  
  `notification_the_adhan_is_played_by`
- EN: Play preview  
  BN: নমুনা শুনুন  
  `notification_play_preview`
- EN: Stop preview  
  BN: নমুনা থামান  
  `notification_stop_preview`
- EN: Uses media volume  
  BN: মিডিয়া ভলিউম ব্যবহার করে  
  `notification_uses_media_volume`
- EN: Plays even when the phone is on silent  
  BN: ফোন সাইলেন্ট থাকলেও বাজে  
  `notification_plays_even_when_the_phone`
- EN: Use alarm volume  
  BN: অ্যালার্ম ভলিউম ব্যবহার করুন  
  `notification_use_alarm_volume`
- EN: Loop until stopped / max time  
  BN: না থামানো পর্যন্ত / সর্বোচ্চ সময় পর্যন্ত বারবার বাজবে  
  `notification_loop_until_stopped_max_time`
- EN: Maximum play time  
  BN: বাজার সর্বোচ্চ সময়  
  `notification_maximum_play_time`
- EN: Playback  
  BN: প্লেব্যাক  
  `notification_playback`
- EN: MP3, OGG, M4A, WAV from your files  
  BN: আপনার ফাইল থেকে MP3, OGG, M4A, WAV  
  `notification_mp3_ogg_m4a_wav_from`
- EN: Custom audio file…  
  BN: নিজস্ব অডিও ফাইল…  
  `notification_custom_audio_file`
- EN: Adhan sound  
  BN: আযানের শব্দ  
  `notification_adhan_sound`
- EN: Pick any ringtone, alarm or notification sound  
  BN: যেকোনো রিংটোন, অ্যালার্ম বা নোটিফিকেশনের শব্দ বেছে নিন  
  `notification_pick_any_ringtone_alarm_or`
- EN: System ringtone / alarm…  
  BN: সিস্টেম রিংটোন / অ্যালার্ম…  
  `notification_system_ringtone_alarm`
- EN: Your sounds  
  BN: আপনার শব্দ  
  `notification_your_sounds`
- EN: Built-in  
  BN: অন্তর্নির্মিত  
  `notification_built_in`
- EN: Later  
  BN: পরে  
  `notification_later`
- EN: Open settings  
  BN: সেটিংস খুলুন  
  `notification_open_settings`
- EN: Android 14+ requires you to allow "Full-screen notifications" for Prayer App so the adhan can show on the lock screen. On the next screen, turn on the switch for Prayer App, then come back.  
  BN: লক স্ক্রিনে আযান দেখাতে অ্যান্ড্রয়েড ১৪+ এ Prayer App-এর জন্য "পূর্ণ স্ক্রিন নোটিফিকেশন" অনুমতি দিতে হয়। পরের স্ক্রিনে Prayer App-এর সুইচটি চালু করে ফিরে আসুন।  
  `notification_android_14_requires_you_to`
- EN: Allow full-screen alarms  
  BN: পূর্ণ স্ক্রিন অ্যালার্মের অনুমতি দিন  
  `notification_allow_full_screen_alarms`
- EN: Pre-prayer reminder  
  BN: নামাজের আগের রিমাইন্ডার  
  `notification_pre_prayer_reminder`
- EN: Show the dua after the adhan finishes  
  BN: আযান শেষ হলে দোয়া দেখান  
  `notification_show_the_dua_after_the`
- EN: Adhan dua  
  BN: আযানের দোয়া  
  `notification_adhan_dua`
- EN: Vibrate  
  BN: কম্পন  
  `notification_vibrate`
- EN: Lock-screen alarm with Stop / Snooze  
  BN: থামান / পরে বাজান বাটনসহ লক স্ক্রিন অ্যালার্ম  
  `notification_lock_screen_alarm_with_stop`
- EN: Show full-screen notification  
  BN: পূর্ণ স্ক্রিন নোটিফিকেশন দেখান  
  `notification_show_full_screen_notification`
- EN: Sound  
  BN: শব্দ  
  `notification_sound`
- EN: Per prayer  
  BN: প্রতিটি নামাজ  
  `notification_per_prayer`
- EN: Notifications & Adhan  
  BN: নোটিফিকেশন ও আযান  
  `notification_notifications_adhan`

## start

- EN: Times are kept in order (each prayer after the previous one, Isha before the next Fajr).  
  BN: সময়গুলো ক্রমানুসারে রাখা হয় (প্রতিটি নামাজ আগেরটির পরে, এশা পরের ফজরের আগে)।  
  `start_time_times_are_kept_in_order`
- EN: Isha before 12:00 PM counts as after midnight (the same night).  
  BN: ১২:০০ পিএম-এর আগের এশা মধ্যরাতের পর (একই রাত) হিসেবে ধরা হয়।  
  `start_time_isha_before_12_00_pm`
- EN: Starts at %1$s  
  BN: শুরু %1$s-এ  
  `start_time_starts_at`
- EN: New start today: %1$s  
  BN: আজকের নতুন শুরুর সময়: %1$s  
  `start_time_new_start_today`
- EN: Set from the masjid's clock time…  
  BN: মসজিদের ঘড়ির সময় থেকে নির্ধারণ করুন…  
  `start_time_set_from_the_masjid_s`
- EN: Allowed: −360 to +360 min (6 hours either way).  
  BN: অনুমোদিত: −৩৬০ থেকে +৩৬০ মিনিট (দুই দিকে ৬ ঘণ্টা)।  
  `start_time_allowed_360_to_360_min`
- EN: Fixed clock time every day  
  BN: প্রতিদিন নির্দিষ্ট ঘড়ির সময়  
  `start_time_fixed_clock_time_every_day`
- EN: Calculated time + offset  
  BN: হিসাবকৃত সময় + সমন্বয়  
  `start_time_calculated_time_offset`
- EN: Calculated today: %1$s  
  BN: আজ হিসাবকৃত: %1$s  
  `start_time_calculated_today`
- EN: %1$s start time  
  BN: %1$s — শুরুর সময়  
  `start_time_start_time`
- EN: These change when each prayer STARTS. The adhan alarm, notifications, widgets, Today and tracking all use the adjusted time. To keep the real start time and add the masjid's congregation time instead, use Settings › Iqamah.  
  BN: এগুলো প্রতিটি নামাজের ওয়াক্ত শুরুর সময় বদলায়। আযান অ্যালার্ম, নোটিফিকেশন, উইজেট, নামাজ পাতা ও ট্র্যাকিং সবই সমন্বিত সময় ব্যবহার করে। আসল শুরুর সময় রেখে মসজিদের জামাতের সময় যোগ করতে চাইলে সেটিংস › ইকামত ব্যবহার করুন।  
  `start_time_these_change_when_each_prayer`
- EN: Prayer start time (adhan)  
  BN: নামাজ শুরুর সময় (আযান)  
  `start_time_prayer_start_time_adhan`
- EN: %1$s · limited to keep prayer order  
  BN: %1$s · নামাজের ক্রম রাখতে সীমিত  
  `start_time_limited_to_keep_prayer_order`
- EN: Calculated %1$s  
  BN: হিসাবকৃত %1$s  
  `start_time_calculated`
- EN: Calculated %1$s %2$s → %3$s  
  BN: হিসাবকৃত %1$s %2$s → %3$s  
  `start_time_calculated_2`
- EN: Fixed %1$s · calculated %2$s  
  BN: নির্দিষ্ট %1$s · হিসাবকৃত %2$s  
  `start_time_fixed_calculated`
- EN: %1$s%2$s min (%3$s h %4$s min)  
  BN: %1$s%2$s মিনিট (%3$s ঘণ্টা %4$s মিনিট)  
  `start_time_min_h_min`
- EN: %1$s%2$s min  
  BN: %1$s%2$s মিনিট  
  `start_time_min`
- EN: 0 min  
  BN: ০ মিনিট  
  `start_time_0_min`

## system

- EN: • Xiaomi / Redmi / POCO: Settings › Apps › Prayer App › Autostart ON, Battery saver: No restrictions.<br>• Samsung: Settings › Battery › Background usage limits – add Prayer App to "Never sleeping apps".<br>• Huawei / Honor: Battery › App launch › Prayer App › Manage manually (all on).<br>• OnePlus / Oppo / Realme / Vivo: Battery › allow background activity and auto-launch.<br>• Keep Prayer App out of any "cleaner" or task-killer apps.  
  BN: • Xiaomi / Redmi / POCO: সেটিংস › অ্যাপস › Prayer App › অটোস্টার্ট চালু, ব্যাটারি সেভার: কোনো সীমাবদ্ধতা নেই।<br>• Samsung: সেটিংস › ব্যাটারি › ব্যাকগ্রাউন্ড ব্যবহারের সীমা – Prayer App-কে "কখনো ঘুমাবে না এমন অ্যাপ"-এ যোগ করুন।<br>• Huawei / Honor: ব্যাটারি › অ্যাপ লঞ্চ › Prayer App › নিজে পরিচালনা করুন (সব চালু)।<br>• OnePlus / Oppo / Realme / Vivo: ব্যাটারি › ব্যাকগ্রাউন্ড কার্যক্রম ও অটো-লঞ্চের অনুমতি দিন।<br>• যেকোনো "ক্লিনার" বা টাস্ক-কিলার অ্যাপ থেকে Prayer App দূরে রাখুন।  
  `system_xiaomi_redmi_poco_settings_apps`
- EN: Phone maker tips  
  BN: ফোন নির্মাতা অনুযায়ী পরামর্শ  
  `system_phone_maker_tips`
- EN: Needed for automatic location  
  BN: স্বয়ংক্রিয় অবস্থানের জন্য দরকার  
  `system_needed_for_automatic_location`
- EN: Manual city in use  
  BN: নিজে নির্ধারিত শহর ব্যবহৃত হচ্ছে  
  `system_manual_city_in_use`
- EN: Needed for the lock-screen alarm  
  BN: লক স্ক্রিন অ্যালার্মের জন্য দরকার  
  `system_needed_for_the_lock_screen`
- EN: Not needed (setting off)  
  BN: দরকার নেই (সেটিং বন্ধ)  
  `system_not_needed_setting_off`
- EN: Full-screen notifications  
  BN: পূর্ণ স্ক্রিন নোটিফিকেশন  
  `system_full_screen_notifications`
- EN: Restricted – may delay or kill the adhan  
  BN: সীমিত – আযান দেরি বা বন্ধ হতে পারে  
  `system_restricted_may_delay_or_kill`
- EN: Unrestricted  
  BN: কোনো সীমাবদ্ধতা নেই  
  `system_unrestricted`
- EN: Battery optimisation  
  BN: ব্যাটারি অপটিমাইজেশন  
  `system_battery_optimisation`
- EN: Not allowed – adhan may be late  
  BN: অনুমতি নেই – আযান দেরিতে হতে পারে  
  `system_not_allowed_adhan_may_be`
- EN: Allowed – adhan is on time  
  BN: অনুমতি আছে – আযান সময়মতো হবে  
  `system_allowed_adhan_is_on_time`
- EN: Alarms & reminders (exact alarms)  
  BN: অ্যালার্ম ও রিমাইন্ডার (নির্দিষ্ট অ্যালার্ম)  
  `system_alarms_reminders_exact_alarms`
- EN: Turned off – tap to enable  
  BN: বন্ধ আছে – চালু করতে ট্যাপ করুন  
  `system_turned_off_tap_to_enable`
- EN: Enabled  
  BN: চালু  
  `system_enabled`
- EN: Adhan notification channel  
  BN: আযান নোটিফিকেশন চ্যানেল  
  `system_adhan_notification_channel`
- EN: Blocked – tap to allow  
  BN: বন্ধ করা আছে – অনুমতি দিতে ট্যাপ করুন  
  `system_blocked_tap_to_allow`
- EN: These system settings can stop the adhan from playing on time. Anything red needs your attention.  
  BN: এই সিস্টেম সেটিংসগুলো সময়মতো আযান বাজতে বাধা দিতে পারে। লাল চিহ্নিত বিষয়গুলোতে আপনার মনোযোগ দরকার।  
  `system_these_system_settings_can_stop`

## times

- EN: Upcoming Islamic holidays  
  BN: আসন্ন ইসলামি দিবস  
  `times_upcoming_islamic_holidays`
- EN: Tap a prayer to cycle its alert: off → silent → beep → adhan  
  BN: সতর্কতা বদলাতে নামাজে ট্যাপ করুন: বন্ধ → নীরব → বিপ → আযান  
  `times_tap_a_prayer_to_cycle`
- EN: Last Third  
  BN: রাতের শেষ তৃতীয়াংশ  
  `times_last_third`
- EN: Next day  
  BN: পরের দিন  
  `times_next_day`
- EN: Previous day  
  BN: আগের দিন  
  `times_previous_day`
- EN: Could not calculate the timetable  
  BN: সময়সূচি হিসাব করা যায়নি  
  `times_could_not_calculate_the_timetable`

## today

- EN: Your download is verified. On the next Android screen, enable ‘Allow from this source’, then press Back. The installer will continue automatically. If you decline, your file stays ready for later.  
  BN: আপনার ডাউনলোড যাচাই হয়েছে। পরের অ্যান্ড্রয়েড স্ক্রিনে ‘এই উৎস থেকে অনুমতি দিন’ চালু করে ফিরে আসুন। ইনস্টলার নিজে থেকেই চলবে। অনুমতি না দিলে ফাইলটি পরের জন্য প্রস্তুত থাকবে।  
  `today_update_ui_your_download_is_verified_on`
- EN: Allow installing updates  
  BN: আপডেট ইনস্টলের অনুমতি দিন  
  `today_update_ui_allow_installing_updates`
- EN: Enable update notifications  
  BN: আপডেট নোটিফিকেশন চালু করুন  
  `today_update_ui_enable_update_notifications`
- EN: Accept to download in the background, then install securely.  
  BN: সম্মতি দিলে ব্যাকগ্রাউন্ডে ডাউনলোড হয়ে নিরাপদে ইনস্টল হবে।  
  `today_update_ui_accept_to_download_in_the`
- EN: Verified download ready to install  
  BN: যাচাইকৃত ডাউনলোড ইনস্টলের জন্য প্রস্তুত  
  `today_update_ui_verified_download_ready_to_insta`
- EN: Confirm the update in Android's installer  
  BN: অ্যান্ড্রয়েডের ইনস্টলারে আপডেট নিশ্চিত করুন  
  `today_update_ui_confirm_the_update_in_android`
- EN: Downloading %1$s%% · you can leave the app  
  BN: ডাউনলোড হচ্ছে %1$s%% · আপনি অ্যাপ ছেড়ে যেতে পারেন  
  `today_update_ui_downloading_you_can_leave_the`
- EN: Update available · %1$s  
  BN: আপডেট পাওয়া যাচ্ছে · %1$s  
  `today_update_ui_update_available`

## other

- EN: Prayer App  
  BN: Prayer App  
  `app_name`
- EN: Done  
  BN: সম্পন্ন  
  `action_done`
- EN: Retry  
  BN: আবার চেষ্টা করুন  
  `action_retry`
- EN: OK  
  BN: ঠিক আছে  
  `action_ok`
- EN: %1$d day  
  BN: %1$d দিন  
  `days.one`
- EN: %1$d days  
  BN: %1$d দিন  
  `days.other`
- EN: History  
  BN: ইতিহাস  
  `tab_history`
- EN: Qada  
  BN: কাযা  
  `tab_qada`
- EN: Nafl  
  BN: নফল  
  `tab_nafl`
- EN: Your history  
  BN: আপনার ইতিহাস  
  `home_history`
- EN: Day, week, month and year in Streaks  
  BN: ধারাবাহিকতায় দিন, সপ্তাহ, মাস ও বছর  
  `home_history_sub`
- EN: Day  
  BN: দিন  
  `range_day`
- EN: Week  
  BN: সপ্তাহ  
  `range_week`
- EN: Month  
  BN: মাস  
  `range_month`
- EN: Year  
  BN: বছর  
  `range_year`
- EN: rk  
  BN: রাকাত  
  `unit_rk`
- EN: pg  
  BN: পৃ.  
  `unit_pg`
- EN: days  
  BN: দিন  
  `unit_days`
- EN: counts  
  BN: বার  
  `unit_counts`
- EN: pages  
  BN: পৃষ্ঠা  
  `unit_pages`
- EN: tap a prayer  
  BN: নামাজে ট্যাপ করুন  
  `hint_tap_prayer`
- EN: optional  
  BN: ঐচ্ছিক  
  `hint_optional`
- EN: %1$d counter  
  BN: %1$dটি কাউন্টার  
  `counters.one`
- EN: %1$d counters  
  BN: %1$dটি কাউন্টার  
  `counters.other`
- EN: needs attention  
  BN: মনোযোগ দরকার  
  `health_attention`
- EN: %1$s on time · %2$s late · %3$s missed  
  BN: %1$s সময়মতো · %2$s দেরিতে · %3$s ছুটেছে  
  `fard_breakdown`
- EN: Tap a prayer to mark or change it.  
  BN: চিহ্নিত বা পরিবর্তন করতে নামাজে ট্যাপ করুন।  
  `fard_tap_hint`
- EN: No prayers tracked in this period yet.  
  BN: এই সময়কালে এখনো কোনো নামাজ ট্র্যাক করা হয়নি।  
  `fard_empty`
- EN: Longest run with all 5: %1$s  
  BN: টানা সবচেয়ে বেশি দিন পাঁচ ওয়াক্ত: %1$s  
  `fard_run`
- EN: Best day: %1$s · %2$d fard  
  BN: সেরা দিন: %1$s · %2$d ফরজ  
  `best_day`
- EN: Open day  
  BN: দিনটি খুলুন  
  `open_day`
- EN: of 12/day  
  BN: দৈনিক ১২-এর মধ্যে  
  `sunnah_of_daily`
- EN: %1$s rakaat  
  BN: %1$s রাকাত  
  `rakaat_n`
- EN: %1$s/%2$s days  
  BN: %1$s/%2$s দিন  
  `days_of`
- EN: Log nafl  
  BN: নফল যোগ করুন  
  `log_nafl`
- EN: Log qada  
  BN: কাযা যোগ করুন  
  `log_qada`
- EN: target %1$s  
  BN: লক্ষ্য %1$s  
  `target_n`
- EN: no target  
  BN: লক্ষ্য নেই  
  `no_target`
- EN: avg %1$s a day  
  BN: দৈনিক গড়ে %1$s  
  `avg_day`
- EN: %1$s (hidden)  
  BN: %1$s (লুকানো)  
  `hidden_item`
- EN: Custom and hidden counters with history are listed too.  
  BN: ইতিহাস আছে এমন নিজস্ব ও লুকানো কাউন্টারও দেখানো হয়।  
  `counters_note`
- EN: Show %1$d more  
  BN: আরও %1$dটি দেখুন  
  `show_more`
- EN: Show less  
  BN: কম দেখুন  
  `show_less`
- EN: %1$s: %2$s  
  BN: %1$s: %2$s  
  `chart_value`
- EN: %1$s: no data  
  BN: %1$s: তথ্য নেই  
  `chart_none`
- EN: Chart: %1$s  
  BN: চার্ট: %1$s  
  `chart_desc`
- EN: Language  
  BN: ভাষা  
  `language_title`
- EN: System default  
  BN: সিস্টেমের ভাষা  
  `language_system`
- EN: English  
  BN: English  
  `language_english`
- EN: বাংলা  
  BN: বাংলা  
  `language_bangla`
- EN: Language  
  BN: ভাষা  
  `language_section`
- EN: Off  
  BN: বন্ধ  
  `mode_off`
- EN: Silent notification  
  BN: নীরব নোটিফিকেশন  
  `mode_silent_notification`
- EN: Beep  
  BN: বিপ  
  `mode_beep`
- EN: Adhan / sound  
  BN: আযান / শব্দ  
  `mode_adhan_sound`
- EN: Standard (Shafi'i, Maliki, Hanbali)  
  BN: সাধারণ (শাফেয়ি, মালেকি, হাম্বলি)  
  `asr_standard_shafi_i_maliki_hanbali`
- EN: Hanafi  
  BN: হানাফি  
  `asr_hanafi`
- EN: None  
  BN: কোনোটি নয়  
  `highlat_none`
- EN: Middle of the night  
  BN: রাতের মধ্যভাগ  
  `highlat_middle_of_the_night`
- EN: One seventh of the night  
  BN: রাতের এক-সপ্তমাংশ  
  `highlat_one_seventh_of_the_night`
- EN: Twilight angle  
  BN: গোধূলির কোণ  
  `highlat_twilight_angle`
- EN: Prayers  
  BN: নামাজ  
  `nav_prayers`
- EN: Times  
  BN: সময়সূচি  
  `nav_times`
- EN: Settings  
  BN: সেটিংস  
  `nav_settings`
- EN: %1$d year  
  BN: %1$d বছর  
  `years.one`
- EN: %1$d years  
  BN: %1$d বছর  
  `years.other`
- EN: %1$d month  
  BN: %1$d মাস  
  `months.one`
- EN: %1$d months  
  BN: %1$d মাস  
  `months.other`
- EN: am  
  BN: এএম  
  `time_am`
- EN: pm  
  BN: পিএম  
  `time_pm`
- EN: AM  
  BN: এএম  
  `time_am_upper`
- EN: PM  
  BN: পিএম  
  `time_pm_upper`
- EN: %1$sh %2$sm  
  BN: %1$s ঘ. %2$s মি.  
  `countdown_hm`
- EN: %1$sm  
  BN: %1$s মি.  
  `countdown_m`
- EN: M  
  BN: সো  
  `weekday_mon_letter`
- EN: W  
  BN: বু  
  `weekday_wed_letter`
- EN: F  
  BN: শু  
  `weekday_fri_letter`
- EN: %1$s: %2$s  
  BN: %1$s: %2$s  
  `grid_cell`
- EN: %1$s of %2$s %3$s  
  BN: %2$s-এর মধ্যে %1$s %3$s  
  `grid_value`
- EN: no data  
  BN: তথ্য নেই  
  `grid_no_data`
- EN: prayed  
  BN: আদায়  
  `grid_unit_prayed`
- EN: Allahumma Rabba hadhihi-d-da'wati-t-tammah…  
  BN: আল্লাহুম্মা রব্বা হাযিহিদ দাওয়াতিত তাম্মাহ…  
  `dua_short`
- EN: Allahumma Rabba hadhihi-d-da'wati-t-tammah, wa-s-salati-l-qa'imah, ati Muhammadan al-wasilata wa-l-fadilah, wa-b'athhu maqaman mahmudan alladhi wa'adtah.<br><br>O Allah, Lord of this perfect call and established prayer, grant Muhammad the intercession and favour, and raise him to the praised station You promised him.  
  BN: আল্লাহুম্মা রব্বা হাযিহিদ দাওয়াতিত তাম্মাহ, ওয়াস সালাতিল কায়িমাহ, আতি মুহাম্মাদানিল ওয়াসিলাতা ওয়াল ফাদিলাহ, ওয়াবআসহু মাকামাম মাহমুদানিল্লাযি ওয়াআদতাহ।<br><br>হে আল্লাহ, এই পরিপূর্ণ আহ্বান ও প্রতিষ্ঠিত নামাজের রব, মুহাম্মাদ (সা.)-কে ওসিলা ও মর্যাদা দান করুন এবং তাঁকে সেই প্রশংসিত স্থানে পৌঁছে দিন যার প্রতিশ্রুতি আপনি তাঁকে দিয়েছেন।  
  `dua_full`
- EN: Midnight  
  BN: মধ্যরাত  
  `midnight`
- EN: MID  
  BN: মধ্য.  
  `midnight_abbr`
- EN: Something went wrong (%1$s). Details are in Settings \> App \> Diagnostics.  
  BN: কিছু একটা সমস্যা হয়েছে (%1$s)। বিস্তারিত সেটিংস \> অ্যাপ \> ডায়াগনস্টিকস-এ আছে।  
  `error_generic`
- EN: %1$d rakaat  
  BN: %1$d রাকাত  
  `rakaat.one`
- EN: %1$d rakaat  
  BN: %1$d রাকাত  
  `rakaat.other`
- EN: Dates use the Umm al-Qura calendar adjusted by %1$s day(s); local moon sighting may differ by a day.  
  BN: তারিখগুলো উম্মুল কুরা ক্যালেন্ডার অনুযায়ী, %1$s দিন সমন্বয়সহ; স্থানীয় চাঁদ দেখার কারণে এক দিন পার্থক্য হতে পারে।  
  `holidays_note_adjusted`
- EN: Dates use the Umm al-Qura calendar; local moon sighting may differ by a day.  
  BN: তারিখগুলো উম্মুল কুরা ক্যালেন্ডার অনুযায়ী; স্থানীয় চাঁদ দেখার কারণে এক দিন পার্থক্য হতে পারে।  
  `holidays_note`
- EN: Backup failed  
  BN: ব্যাকআপ ব্যর্থ হয়েছে  
  `local_backup_worker_backup_failed`
- EN: Unsupported preference type  
  BN: অসমর্থিত সেটিংসের ধরন  
  `preference_json_unsupported_preference_type`
- EN: Too many preferences  
  BN: অতিরিক্ত সেটিংস  
  `preference_json_too_many_preferences`
- EN: Unsupported preference  
  BN: অসমর্থিত সেটিং  
  `preference_json_unsupported_preference`
- EN: Choose a day, week, month or year  
  BN: দিন, সপ্তাহ, মাস বা বছর বেছে নিন  
  `worship_summary_choose_a_day_week_month`
- EN: Increase %1$s  
  BN: %1$s বাড়ান  
  `components_increase`
- EN: Decrease %1$s  
  BN: %1$s কমান  
  `components_decrease`
- EN: Iqama in %1$s  
  BN: ইকামতের বাকি %1$s  
  `prayers_iqama_in`
- EN: %1$s %2$s %3$s at %4$s  
  BN: %1$s %2$s %3$s, %4$s-এ  
  `prayers_at`
- EN: left until  
  BN: বাকি আছে  
  `prayers_left_until`
- EN: since %1$s  
  BN: %1$s-এর পর থেকে  
  `prayers_since`
- EN: Could not calculate prayer times  
  BN: নামাজের সময় হিসাব করা যায়নি  
  `prayers_could_not_calculate_prayer_times`
- EN: 5 prayed  
  BN: ৫ আদায়  
  `charts_5_prayed`
- EN: No data  
  BN: তথ্য নেই  
  `charts_no_data`
- EN: Rate chart  
  BN: হারের চার্ট  
  `charts_rate_chart`
- EN: in %1$s d  
  BN: %1$s দিন পর  
  `calendar_in_d`
- EN: Islamic Holidays  
  BN: ইসলামি দিবস  
  `calendar_islamic_holidays`
- EN: Next month  
  BN: পরের মাস  
  `calendar_next_month`
- EN: Previous month  
  BN: আগের মাস  
  `calendar_previous_month`
- EN: Monthly Calendar  
  BN: মাসিক ক্যালেন্ডার  
  `calendar_monthly_calendar`
- EN: Installer confirmation was missing  
  BN: ইনস্টলারের নিশ্চিতকরণ পাওয়া যায়নি  
  `install_receiver_installer_confirmation_was_miss`
- EN: Update  
  BN: আপডেট  
  `install_receiver_update`
- EN: Tap Update to finish in Android's installer  
  BN: অ্যান্ড্রয়েডের ইনস্টলারে শেষ করতে আপডেট চাপুন  
  `install_receiver_tap_update_to_finish_in`
- EN: Confirm prayer app update  
  BN: Prayer App আপডেট নিশ্চিত করুন  
  `install_receiver_confirm_prayer_app_update`
- EN: Could not load widget. Open the app to retry.  
  BN: উইজেট লোড করা যায়নি। আবার চেষ্টা করতে অ্যাপ খুলুন।  
  `widgets_could_not_load_widget_open`
- EN: off  
  BN: বন্ধ  
  `off_lower`
