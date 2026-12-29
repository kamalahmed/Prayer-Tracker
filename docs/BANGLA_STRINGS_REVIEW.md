# Bangla strings review (beta.15)

All 1227 English / Bangla pairs in the app, grouped by key prefix. Sources: `app/src/main/res/values/strings.xml` and `app/src/main/res/values-bn/strings.xml`.

Placeholders such as `%1$s` and `%2$d` are filled in by the app and must stay in any corrected translation. `%%` prints a percent sign. Keys starting with `date_` are date patterns, not text.

## Terms used

| English | Bangla |
|---|---|
| Fajr | ফজর |
| Dhuhr | যোহর |
| Asr | আসর |
| Maghrib | মাগরিব |
| Isha | এশা |
| Jumu'ah | জুমআ |
| Sunrise | সূর্যোদয় |
| Tahajjud | তাহাজ্জুদ |
| Qada | কাযা |
| Nafl | নফল |
| Sunnah | সুন্নত |
| Fard | ফরজ |
| Witr | বিতর |
| Iqamah | ইকামত |
| Adhan | আযান |
| Prayer | নামাজ |
| Qibla | কিবলা |
| Tasbih | তাসবিহ |
| Dhikr | যিকির |
| Durud / Salawat | দরুদ |
| Istighfar | ইস্তিগফার |
| Quran | কুরআন |
| Ruqyah | রুকইয়াহ |
| Mosque | মসজিদ |
| Streak | ধারাবাহিকতা / ধারা |
| AM / PM | পূর্বাহ্ণ / অপরাহ্ণ |

## widget

| Key | English | বাংলা |
|---|---|---|
| `widget_desc_next` | Next prayer with live countdown | পরবর্তী নামাজ ও চলমান কাউন্টডাউন |
| `widget_desc_wide` | All five prayers in a row with the hijri day | এক সারিতে পাঁচ ওয়াক্ত নামাজ ও হিজরি দিন |
| `widget_desc_streak` | Next prayer plus today's progress and streak | পরবর্তী নামাজ, আজকের অগ্রগতি ও ধারাবাহিকতা |
| `widget_desc_tracker` | Tap a prayer to mark it prayed and keep your streak | নামাজে ট্যাপ করে আদায় চিহ্নিত করুন এবং ধারাবাহিকতা ধরে রাখুন |
| `widget_desc_large` | Dashboard: ring countdown, all prayers, hijri date and streak | ড্যাশবোর্ড: বৃত্তাকার কাউন্টডাউন, সব নামাজ, হিজরি তারিখ ও ধারাবাহিকতা |
| `widget_desc_minimal` | Just the next prayer, as text | শুধু পরবর্তী নামাজ, লেখা হিসেবে |
| `widget_customize` | Customize widget | উইজেট সাজান |
| `widget_tasbih` | Tasbih counter | তাসবিহ কাউন্টার |
| `widget_iqamah` | Adhan + Iqamah | আযান + ইকামত |
| `widget_start_time` | Start time | শুরুর সময় |
| `widget_iqamah_time` | Iqamah time | ইকামতের সময় |
| `widget_both` | Both | দুটোই |
| `widget_glass` | Glass | গ্লাস |
| `widget_solid` | Solid | সলিড |
| `widget_minimal` | Minimal | সাধারণ |
| `widget_gradient` | Gradient | গ্রেডিয়েন্ট |
| `widget_light` | Light | হালকা |
| `widget_top` | Top | ওপরে |
| `widget_center` | Center | মাঝে |
| `widget_bottom` | Bottom | নিচে |
| `widget_above_tick` | Above tick | টিকের ওপরে |
| `widget_below_tick` | Below tick | টিকের নিচে |
| `widget_regular` | Regular | সাধারণ |
| `widget_medium` | Medium | মাঝারি |
| `widget_bold` | Bold | গাঢ় |
| `widget_follow_app` | Follow app | অ্যাপ অনুযায়ী |
| `widget_on` | On | চালু |
| `widget_kind_next_prayer` | Next prayer | পরবর্তী নামাজ |
| `widget_kind_desc_next_small` | 2×2 · next prayer, time and live countdown | ২×২ · পরবর্তী নামাজ, সময় ও চলমান কাউন্টডাউন |
| `widget_kind_all_prayers` | All prayers | সব নামাজ |
| `widget_kind_desc_all_wide` | 4×1 · all five prayers in a row with the hijri day | ৪×১ · এক সারিতে পাঁচ ওয়াক্ত নামাজ ও হিজরি দিন |
| `widget_kind_next_streak` | Next + streak | পরবর্তী + ধারা |
| `widget_kind_desc_next_streak` | 3×2 · next prayer, today's progress and streak | ৩×২ · পরবর্তী নামাজ, আজকের অগ্রগতি ও ধারাবাহিকতা |
| `widget_kind_streak_tracker` | Streak tracker | ধারা ট্র্যাকার |
| `widget_kind_desc_tracker` | 4×1 · tap a prayer to mark it prayed | ৪×১ · আদায় চিহ্নিত করতে নামাজে ট্যাপ করুন |
| `widget_kind_dashboard` | Dashboard | ড্যাশবোর্ড |
| `widget_kind_desc_large` | 4×3 · ring, all prayers, hijri date and streak | ৪×৩ · বৃত্ত, সব নামাজ, হিজরি তারিখ ও ধারাবাহিকতা |
| `widget_kind_minimal_text` | Minimal text | শুধু লেখা |
| `widget_kind_desc_minimal` | Text only · next prayer on one line | শুধু লেখা · এক লাইনে পরবর্তী নামাজ |
| `widget_kind_desc_tasbih` | 2×2 · tap to count a selected daily worship | ২×২ · নির্বাচিত দৈনিক ইবাদত গুনতে ট্যাপ করুন |
| `widget_kind_desc_iqamah_table` | 4×3 · all prayers with both time columns | ৪×৩ · দুই সময়ের কলামসহ সব নামাজ |
| `widget_day_streak_one` | day streak | দিন টানা |
| `widget_day_streak_many` | days streak | দিন টানা |
| `widget_counter` | Counter | কাউন্টার |
| `widget_accent_selected` | %1$s accent, selected | %1$s রং, নির্বাচিত |
| `widget_accent_desc` | %1$s accent | %1$s রং |
| `widget_studio_your_launcher_doesn_t_support` | Your launcher doesn't support adding widgets from apps | আপনার লঞ্চার অ্যাপ থেকে উইজেট যোগ করা সমর্থন করে না |
| `widget_studio_add_to_home_screen` |  Add to home screen |  হোম স্ক্রিনে যোগ করুন |
| `widget_studio_customize` | Customize | সাজান |
| `widget_studio_placed_widget` | Placed widget %1$s | বসানো উইজেট %1$s |
| `widget_studio_add_a_widget_from_your` | Add a widget from your home screen (long-press → Widgets → Prayer App) or with the button below. Each widget has its own theme, transparency, sizes and spacing. | হোম স্ক্রিন থেকে (চেপে ধরুন → উইজেট → Prayer App) অথবা নিচের বাটন দিয়ে উইজেট যোগ করুন। প্রতিটি উইজেটের নিজস্ব থিম, স্বচ্ছতা, আকার ও ফাঁকা জায়গা আছে। |
| `widget_studio_couldn_t_load_widget_previews` | Couldn't load widget previews. Try again later. | উইজেটের প্রিভিউ লোড করা যায়নি। পরে আবার চেষ্টা করুন। |
| `widget_config_activity_couldn_t_load_the_widget` | Couldn't load the widget settings. Close and try again. | উইজেটের সেটিংস লোড করা যায়নি। বন্ধ করে আবার চেষ্টা করুন। |
| `widget_config_abbreviated_names` | Abbreviated names | সংক্ষিপ্ত নাম |
| `widget_config_all_prayers_with_icons_and` | All prayers with icons and times, even when the launcher reports a small size | লঞ্চার ছোট আকার জানালেও আইকন ও সময়সহ সব নামাজ |
| `widget_config_always_show_full_layout` | Always show full layout | সবসময় পূর্ণ লেআউট দেখান |
| `widget_config_islamic_midnight` | Islamic midnight | ইসলামি মধ্যরাত |
| `widget_config_12_hour_clock_only` | 12-hour clock only | শুধু ১২ ঘণ্টার ঘড়িতে |
| `widget_config_am_pm` | am / pm | পূর্বাহ্ণ / অপরাহ্ণ |
| `widget_config_icons` | Icons | আইকন |
| `widget_config_countdown` | Countdown | কাউন্টডাউন |
| `widget_config_show` | Show | দেখান |
| `widget_config_font_weight` | Font weight | লেখার পুরুত্ব |
| `widget_config_icon_size` | Icon size | আইকনের আকার |
| `widget_config_text_size` | Text size | লেখার আকার |
| `widget_config_text_icons` | Text & icons | লেখা ও আইকন |
| `widget_config_box_size` | Box size | বক্সের আকার |
| `widget_config_position_in_cell` | Position in cell | ঘরে অবস্থান |
| `widget_config_dp` | %1$s dp | %1$s dp |
| `widget_config_spacing_between_items` | Spacing between items | আইটেমের মাঝের ফাঁক |
| `widget_config_horizontal_padding_start_end` | Horizontal padding (start/end) | আনুভূমিক প্যাডিং (শুরু/শেষ) |
| `widget_config_vertical_padding_top_bottom` | Vertical padding (top/bottom) | উল্লম্ব প্যাডিং (ওপর/নিচ) |
| `widget_config_corner_radius` | Corner radius | কোণের বাঁক |
| `widget_config_layout` | Layout | লেআউট |
| `widget_config_prayer_times_around_ticks` | Prayer times around ticks | টিকের পাশে নামাজের সময় |
| `widget_config_wide` | Wide | চওড়া |
| `widget_config_square` | Square | বর্গাকার |
| `widget_config_preview_height` | Preview height | প্রিভিউর উচ্চতা |
| `widget_config_preview_width` | Preview width | প্রিভিউর প্রস্থ |
| `widget_config_use_the_launcher_s_handles` | Use the launcher's handles to resize the actual widget. Preview dimensions simulate that allocation. | আসল উইজেটের আকার বদলাতে লঞ্চারের হ্যান্ডেল ব্যবহার করুন। প্রিভিউর মাপ সেই জায়গাটি অনুকরণ করে। |
| `widget_config_outer_margin` | Outer margin | বাইরের মার্জিন |
| `widget_config_overall_content_scale` | Overall content scale | সামগ্রিক কনটেন্টের মাপ |
| `widget_config_off_wrap_content_the_launcher` | Off: wrap content; the launcher still reserves its grid cells | বন্ধ: কনটেন্ট অনুযায়ী মাপ; লঞ্চার তবুও গ্রিডের ঘরগুলো রেখে দেয় |
| `widget_config_fill_the_entire_cell` | Fill the entire cell | পুরো ঘর ভরে দিন |
| `widget_config_coverage_size` | Coverage & size | বিস্তার ও আকার |
| `widget_config_opacity` | Opacity | অস্বচ্ছতা |
| `widget_config_accent` | Accent | প্রধান রং |
| `widget_config_theme` | Theme | থিম |
| `widget_config_times_to_show` | Times to show | যে সময় দেখাবে |
| `widget_config_add_custom_counters_in_streaks` | Add custom counters in Streaks → Nafl → Customize worship. | ধারাবাহিকতা → নফল → ইবাদতের তালিকা সাজান থেকে নিজস্ব কাউন্টার যোগ করুন। |
| `widget_config_tap_to_switch_wallpaper` | Tap to switch wallpaper | ওয়ালপেপার বদলাতে ট্যাপ করুন |
| `widget_config_save` |   Save |   সংরক্ষণ করুন |
| `widget_config_add_widget` |   Add widget |   উইজেট যোগ করুন |
| `widget_config_widget_preview` | Widget preview | উইজেট প্রিভিউ |
| `widget_ui_open` | Open | খুলুন |
| `widget_ui_select_a_counter` | Select a counter | কাউন্টার বাছুন |
| `widget_ui_today_tap_1` | Today · tap +1 | আজ · ট্যাপ +১ |
| `widget_ui_tap_1` | tap +1 | ট্যাপ +১ |
| `widget_ui_target` | Target %1$s | লক্ষ্য %1$s |
| `widget_ui_day_streak_best` | day streak · best %1$s | দিন টানা · সেরা %1$s |
| `widget_ui_in` | in  | বাকি  |
| `widget_ui_iqamah` | %1$s<br>Iqamah %2$s | %1$s<br>ইকামত %2$s |
| `widget_preview_tasbih_desc` | Istighfar counter, 33 of 100, progress ring | ইস্তিগফার কাউন্টার, ১০০-এর মধ্যে ৩৩, অগ্রগতির বৃত্ত |

## qibla

| Key | English | বাংলা |
|---|---|---|
| `qibla_title` | Qibla | কিবলা |
| `qibla_change_location` | Change location | অবস্থান বদলান |
| `qibla_help` | How to find the Qibla | কিভাবে কিবলা খুঁজবেন |
| `qibla_from_north` | Qibla is %1$d° from North | কিবলা উত্তর দিক থেকে %1$d° |
| `qibla_degrees` | %1$d° | %1$d° |
| `qibla_turn_right` | turn right | ডানে ঘুরুন |
| `qibla_turn_left` | turn left | বামে ঘুরুন |
| `qibla_turn_right_deg` | Turn right %1$d° | ডানে %1$d° ঘুরুন |
| `qibla_turn_left_deg` | Turn left %1$d° | বামে %1$d° ঘুরুন |
| `qibla_aligned` | You're facing the Qibla | আপনি কিবলার দিকে মুখ করে আছেন |
| `qibla_turn_hint` | Turn your body slowly until the Kaaba icon sits under the ▲ pointer at the top. | ধীরে ধীরে শরীর ঘোরান, যতক্ষণ না কাবার চিহ্নটি ওপরের ▲ নির্দেশকের নিচে আসে। |
| `qibla_aligned_hint` | The Kaaba is under the top pointer. You can pray in this direction. | কাবা ওপরের নির্দেশকের নিচে আছে। আপনি এই দিকে নামাজ পড়তে পারেন। |
| `qibla_summary` | Qibla %1$d° · %2$s km to Makkah | কিবলা %1$d° · মক্কা %2$s কিমি দূরে |
| `qibla_from_north_label` | from North | উত্তর থেকে |
| `qibla_km` | %1$s km | %1$s কিমি |
| `qibla_to_makkah` | to Makkah | মক্কা পর্যন্ত |
| `qibla_accuracy` | Accuracy %1$d%% | নির্ভুলতা %1$d%% |
| `qibla_tick_hint` | Light tick every 10° as you turn | ঘোরার সময় প্রতি ১০°-তে হালকা কম্পন |
| `qibla_aligned_haptic` | Stronger vibration when aligned | সঠিক দিকে এলে জোরালো কম্পন |
| `qibla_haptics_off` | Haptics are off | কম্পন বন্ধ আছে |
| `qibla_any_orientation` | Works in any orientation | যেভাবেই ধরুন, কাজ করে |
| `qibla_any_orientation_body` | Flat, upright, landscape, left or right hand. | সমানভাবে, খাড়াভাবে, আড়াআড়ি, বাম বা ডান হাতে। |
| `qibla_north` | N | উ |
| `qibla_east` | E | পূ |
| `qibla_south` | S | দ |
| `qibla_west` | W | প |
| `qibla_waiting` | Starting compass… | কম্পাস চালু হচ্ছে… |
| `qibla_no_data` | The compass sensor is not sending data. Close other compass apps, then reopen this tab, or restart the phone. | কম্পাস সেন্সর থেকে তথ্য আসছে না। অন্য কম্পাস অ্যাপ বন্ধ করে এই ট্যাবটি আবার খুলুন, অথবা ফোন রিস্টার্ট করুন। |
| `qibla_no_sensor` | This phone has no magnetic sensor, so the direction can't be shown live. | এই ফোনে চৌম্বক সেন্সর নেই, তাই দিক সরাসরি দেখানো যাচ্ছে না। |
| `qibla_static_hint` | Use this bearing with any compass. The dial is drawn with north at the top. | যেকোনো কম্পাসের সাথে এই কোণটি ব্যবহার করুন। ডায়ালের ওপরে উত্তর দিক ধরা হয়েছে। |
| `qibla_static_center` | from North | উত্তর থেকে |
| `qibla_calibrate_needed` | Calibration needed · tap to fix | ক্যালিব্রেশন দরকার · ঠিক করতে ট্যাপ করুন |
| `qibla_interference` | Magnetic interference nearby · tap to fix | কাছে চৌম্বকীয় বাধা · ঠিক করতে ট্যাপ করুন |
| `qibla_sensor` | Sensor: %1$s | সেন্সর: %1$s |
| `qibla_sensor_geomag` | Geomagnetic rotation vector | ভূচৌম্বকীয় রোটেশন ভেক্টর |
| `qibla_sensor_accel` | Accelerometer + magnetometer | অ্যাক্সিলোমিটার + ম্যাগনেটোমিটার |
| `qibla_location_permission` | Automatic location is on but location permission is off, so the Qibla uses your last saved place. | স্বয়ংক্রিয় অবস্থান চালু আছে কিন্তু অবস্থানের অনুমতি বন্ধ, তাই কিবলা আপনার সর্বশেষ সংরক্ষিত স্থান ব্যবহার করছে। |
| `qibla_allow_location` | Allow location | অবস্থানের অনুমতি দিন |
| `qibla_howto_sub` | Hold your phone any way that feels natural. | যেভাবে স্বাচ্ছন্দ্য বোধ করেন, সেভাবেই ফোন ধরুন। |
| `qibla_pose_flat` | Flat | সমানভাবে |
| `qibla_pose_flat_sub` | In your palm | হাতের তালুতে |
| `qibla_pose_upright` | Upright | খাড়াভাবে |
| `qibla_pose_upright_sub` | In front of you | আপনার সামনে |
| `qibla_pose_landscape` | Landscape | আড়াআড়ি |
| `qibla_pose_landscape_sub` | Sideways | পাশ করে |
| `qibla_pose_hand` | Either hand | যেকোনো হাতে |
| `qibla_pose_hand_sub` | Left or right | বাম বা ডান |
| `qibla_step1` | Turn your body slowly, keeping the phone in front of you. | ফোনটি সামনে রেখে ধীরে ধীরে শরীর ঘোরান। |
| `qibla_step2` | Stop when the Kaaba icon is under the ▲ pointer. You feel light ticks as you turn and a stronger vibration when aligned. | কাবার চিহ্ন ▲ নির্দেশকের নিচে এলে থামুন। ঘোরার সময় হালকা কম্পন এবং সঠিক দিকে এলে জোরালো কম্পন অনুভব করবেন। |
| `qibla_step3` | Keep away from metal, magnets and magnetic cases. | ধাতু, চুম্বক ও চুম্বকযুক্ত কেস থেকে দূরে থাকুন। |
| `qibla_step4` | Haptics follow the app's vibration setting. Turn that off to silence them here too. | কম্পন অ্যাপের ভাইব্রেশন সেটিং অনুসরণ করে। সেটি বন্ধ করলে এখানেও বন্ধ থাকবে। |
| `qibla_haptics_toggle` | Haptics (shared with Tasbih and Qada) | কম্পন (তাসবিহ ও কাযার সাথে একই) |
| `qibla_got_it` | Got it | বুঝেছি |
| `qibla_calibrate_title` | Calibrate the compass | কম্পাস ক্যালিব্রেট করুন |
| `qibla_calibrate_sub` | The compass needs a quick reset to be accurate. | নির্ভুল হওয়ার জন্য কম্পাসটি একবার রিসেট করা দরকার। |
| `qibla_interference_sub` | Metal or a magnet nearby is pulling the compass off course. | কাছের কোনো ধাতু বা চুম্বক কম্পাসকে ভুল দিকে টানছে। |
| `qibla_compass_accuracy` | Compass accuracy | কম্পাসের নির্ভুলতা |
| `qibla_q_low` | Low | কম |
| `qibla_q_fair` | Fair | মোটামুটি |
| `qibla_q_good` | Good | ভালো |
| `qibla_q_interference` | Interference | বাধা |
| `qibla_cal1` | Move the phone in a figure-8 a few times. | ফোনটি কয়েকবার ইংরেজি ৮-এর মতো করে ঘোরান। |
| `qibla_cal2` | Step away from metal, electronics and magnetic cases. | ধাতু, ইলেকট্রনিক যন্ত্র ও চুম্বকযুক্ত কেস থেকে সরে যান। |
| `qibla_field` | Magnetic field: %1$d µT (normal is about 25–65) | চৌম্বক ক্ষেত্র: %1$d µT (স্বাভাবিক প্রায় ২৫–৬৫) |
| `qibla_sensor_rotation_vector_gyro_magnetometer` | Rotation vector (gyro + magnetometer) | রোটেশন ভেক্টর (জাইরো + ম্যাগনেটোমিটার) |

## summary

| Key | English | বাংলা |
|---|---|---|
| `summary_your_day` | Your day | আপনার দিন |
| `summary_your_week` | Your week | আপনার সপ্তাহ |
| `summary_so_far` | %1$s · so far | %1$s · এখন পর্যন্ত |
| `summary_body` | %1$s fard · %2$s Sunnah rakaat · %3$s other nafl · %4$s other worship · %5$s dhikr · %6$s Quran pages (%7$s days) · %8$s Qada recovered | %1$s ফরজ · %2$s রাকাত সুন্নত · %3$s অন্যান্য নফল · %4$s অন্যান্য ইবাদত · %5$s যিকির · %6$s পৃষ্ঠা কুরআন (%7$s দিন) · %8$s কাযা আদায় |
| `summary_view` | View summary | সারাংশ দেখুন |
| `summary_channel` | Daily & weekly summaries | দৈনিক ও সাপ্তাহিক সারাংশ |
| `summary_channel_desc` | Optional private reflections on recorded worship | সংরক্ষিত ইবাদতের ওপর ঐচ্ছিক ব্যক্তিগত পর্যালোচনা |
| `summary_notifications_could_not_record_summary_d` | Could not record summary delivery | সারাংশ পাঠানোর তথ্য লেখা যায়নি |

## prayer

| Key | English | বাংলা |
|---|---|---|
| `prayer_fajr` | Fajr | ফজর |
| `prayer_sunrise` | Sunrise | সূর্যোদয় |
| `prayer_dhuhr` | Dhuhr | যোহর |
| `prayer_asr` | Asr | আসর |
| `prayer_maghrib` | Maghrib | মাগরিব |
| `prayer_isha` | Isha | এশা |
| `prayer_witr` | Witr | বিতর |
| `prayer_abbr_fajr` | FJR | ফজর |
| `prayer_abbr_sunrise` | SUN | উদয় |
| `prayer_abbr_dhuhr` | DHR | যোহর |
| `prayer_abbr_asr` | ASR | আসর |
| `prayer_abbr_maghrib` | MGB | মাগ. |
| `prayer_abbr_isha` | ISH | এশা |
| `prayer_jumuah` | Jumu'ah | জুমআ |
| `prayer_abbr_witr` | WTR | বিতর |
| `prayer_settings_close` | Close | বন্ধ করুন |
| `prayer_settings_last_crash` | Last crash | সর্বশেষ ক্র্যাশ |
| `prayer_settings_clear_diagnostics` | Clear diagnostics | ডায়াগনস্টিকস মুছুন |
| `prayer_settings_diagnostics_copied` | Diagnostics copied | ডায়াগনস্টিকস কপি হয়েছে |
| `prayer_settings_copies_the_crash_and_error` | Copies the crash and error log (no location or personal data) to share with the developer | ডেভেলপারকে পাঠাতে ক্র্যাশ ও ত্রুটির লগ কপি করে (কোনো অবস্থান বা ব্যক্তিগত তথ্য নেই) |
| `prayer_settings_copy_diagnostics` | Copy diagnostics | ডায়াগনস্টিকস কপি করুন |
| `prayer_settings_no_crashes_recorded` | No crashes recorded | কোনো ক্র্যাশ রেকর্ড হয়নি |
| `prayer_settings_last_crash_report` | Last crash report | সর্বশেষ ক্র্যাশ রিপোর্ট |
| `prayer_settings_diagnostics` | Diagnostics | ডায়াগনস্টিকস |
| `prayer_settings_calculation_location_notificatio` | Calculation, location, notification and sound settings go back to defaults (Sharjah, Authority of Dubai). | হিসাব পদ্ধতি, অবস্থান, নোটিফিকেশন ও শব্দের সেটিংস ডিফল্টে ফিরে যাবে (শারজাহ, দুবাই কর্তৃপক্ষ)। |
| `prayer_settings_reset_all_settings` | Reset all settings? | সব সেটিংস রিসেট করবেন? |
| `prayer_settings_prayer_log_and_widgets_are` | Prayer log and widgets are kept | নামাজের রেকর্ড ও উইজেট থেকে যাবে |
| `prayer_settings_reset_all_settings_2` | Reset all settings | সব সেটিংস রিসেট করুন |
| `prayer_settings_show_onboarding_again` | Show onboarding again | প্রাথমিক সেটআপ আবার দেখান |
| `prayer_settings_manage` | Manage | ব্যবস্থাপনা |
| `prayer_settings_no_accounts_no_analytics_locatio` | No accounts, no analytics. Location stays on the device and is only used to calculate times. | কোনো অ্যাকাউন্ট নেই, কোনো অ্যানালিটিক্স নেই। অবস্থান ডিভাইসেই থাকে এবং শুধু সময় হিসাবের জন্য ব্যবহৃত হয়। |
| `prayer_settings_privacy` | Privacy | গোপনীয়তা |
| `prayer_settings_world_cities_from_geonames_geona` | World cities from GeoNames (geonames.org), licensed CC BY 4.0. Bundled offline. | বিশ্বের শহরের তথ্য GeoNames (geonames.org) থেকে, CC BY 4.0 লাইসেন্সে। অফলাইনে অন্তর্ভুক্ত। |
| `prayer_settings_city_database` | City database | শহরের ডেটাবেস |
| `prayer_settings_beautiful_adhan_ogg_by_adam` | "Beautiful adhan.ogg" by Adam-synagda and "Adhan.ogg" by Aishatu98, Wikimedia Commons, CC0 (public domain) | Adam-synagda-এর "Beautiful adhan.ogg" এবং Aishatu98-এর "Adhan.ogg", উইকিমিডিয়া কমন্স, CC0 (পাবলিক ডোমেইন) |
| `prayer_settings_adhan_recordings` | Adhan recordings | আযানের রেকর্ডিং |
| `prayer_settings_version_offline_prayer_times_adh` | Version %1$s · offline prayer times, adhan, widgets and tracker | সংস্করণ %1$s · অফলাইন নামাজের সময়, আযান, উইজেট ও ট্র্যাকার |
| `prayer_settings_prayer_app` | Prayer App | Prayer App |
| `prayer_settings_about` | About | পরিচিতি |
| `prayer_settings_app` | App | অ্যাপ |
| `prayer_settings_iqamah` | Iqamah | ইকামত |
| `prayer_settings_notifications_are_not_allowed_th` | Notifications are not allowed; the iqamah reminder remains off. | নোটিফিকেশনের অনুমতি নেই; ইকামতের রিমাইন্ডার বন্ধ থাকবে। |
| `prayer_settings_shows_time_elapsed_since_the` | Shows time elapsed since the current prayer began, for this many minutes. | বর্তমান নামাজ শুরুর পর কত সময় পেরিয়েছে তা এত মিনিট পর্যন্ত দেখায়। |
| `prayer_settings_count_up` | Count-up | অতিবাহিত সময় |
| `prayer_settings_after_a_prayer_starts` | After a prayer starts | নামাজের ওয়াক্ত শুরুর পরে |
| `prayer_settings_the_islamic_day_starts_at` | The Islamic day starts at sunset | ইসলামি দিন সূর্যাস্তে শুরু হয় |
| `prayer_settings_advance_after_maghrib` | Advance after Maghrib | মাগরিবের পর পরের দিন ধরুন |
| `prayer_settings_day` | %1$s day | %1$s দিন |
| `prayer_settings_day_2` | +%1$s day | +%1$s দিন |
| `prayer_settings_adjustment` | Adjustment | সমন্বয় |
| `prayer_settings_hijri_date` | Hijri date | হিজরি তারিখ |
| `prayer_settings_fjr_dhr_asr_mgb_ish` | FJR, DHR, ASR, MGB, ISH | ফজর, যোহর, আসর, মাগ., এশা |
| `prayer_settings_abbreviated_prayer_names` | Abbreviated prayer names | নামাজের সংক্ষিপ্ত নাম |
| `prayer_settings_24_hour_clock` | 24-hour clock | ২৪ ঘণ্টার ঘড়ি |
| `prayer_settings_format` | Format | ফরম্যাট |
| `prayer_settings_time` | Time | সময় |
| `prayer_settings_enter_coordinates` | Enter coordinates | স্থানাঙ্ক দিন |
| `prayer_settings_choose_a_city` | Choose a city | একটি শহর বেছে নিন |
| `prayer_settings_times_are_only_recalculated_when` | Times are only recalculated when you move further than this. | এর চেয়ে বেশি দূরে গেলেই কেবল সময় আবার হিসাব করা হয়। |
| `prayer_settings_geofence` | Geofence | জিওফেন্স |
| `prayer_settings_update_now` | Update now | এখনই হালনাগাদ করুন |
| `prayer_settings_uses_network_gps_occasionally_lo` | Uses network/GPS occasionally, low power | মাঝে মাঝে নেটওয়ার্ক/জিপিএস ব্যবহার করে, কম ব্যাটারি খরচ |
| `prayer_settings_automatic_location` | Automatic location | স্বয়ংক্রিয় অবস্থান |
| `prayer_settings_current` | Current | বর্তমান |
| `prayer_settings_location` | Location | অবস্থান |
| `prayer_settings_location_permission_denied_choos` | Location permission denied – choose a city instead | অবস্থানের অনুমতি দেওয়া হয়নি – এর বদলে একটি শহর বেছে নিন |
| `prayer_settings_high_latitude_rule` | High latitude rule | উচ্চ অক্ষাংশের নিয়ম |
| `prayer_settings_fajr_isha` | Fajr %1$s°, Isha %2$s° | ফজর %1$s°, এশা %2$s° |
| `prayer_settings_fajr_isha_min` | Fajr %1$s°, Isha +%2$s min | ফজর %1$s°, এশা +%2$s মিনিট |
| `prayer_settings_method` | Method | পদ্ধতি |
| `prayer_settings_today_with_these_settings` | Today with these settings | এই সেটিংসে আজ |
| `prayer_settings_calculation` | Calculation | হিসাব পদ্ধতি |
| `prayer_settings_invalid_settings` | Invalid settings | অবৈধ সেটিংস |

## status

| Key | English | বাংলা |
|---|---|---|
| `status_on_time` | On time | সময়মতো |
| `status_late` | Late | দেরিতে |
| `status_missed` | Missed | ছুটে গেছে |
| `status_clear` | Clear | মুছুন |
| `status_not_marked` | Not marked | চিহ্নিত নয় |
| `status_upcoming` | Not due yet | এখনো সময় হয়নি |
| `status_missed_lower` | missed | ছুটে গেছে |

## fmt

| Key | English | বাংলা |
|---|---|---|
| `fmt_percent` | %1$d%% | %1$d%% |
| `fmt_of` | %1$s / %2$s | %1$s / %2$s |
| `fmt_of_short` | %1$s/%2$s | %1$s/%2$s |
| `fmt_pair` | %1$s: %2$s | %1$s: %2$s |
| `fmt_dash` | — | — |
| `fmt_plus` | +%1$s | +%1$s |
| `fmt_minus` | −%1$s | −%1$s |
| `fmt_k` | %1$sK | %1$s হাজার |
| `fmt_m` | %1$sM | %1$s মিলিয়ন |
| `fmt_b` | %1$sB | %1$s বিলিয়ন |
| `fmt_range` | %1$s – %2$s | %1$s – %2$s |
| `fmt_dot` | %1$s · %2$s | %1$s · %2$s |
| `fmt_sentences` | %1$s %2$s | %1$s %2$s |
| `fmt_tip_join` | .  | ।  |
| `fmt_slash_of` | /%1$s | /%1$s |
| `fmt_out_of` | / %1$s | / %1$s |
| `fmt_lakh` | %1$s lakh | %1$s লাখ |
| `fmt_crore` | %1$s crore | %1$s কোটি |

## date

| Key | English | বাংলা |
|---|---|---|
| `date_day` | EEE, d MMM | EEE, d MMM |
| `date_day_full` | EEEE, d MMM yyyy | EEEE, d MMM yyyy |
| `date_day_long` | EEE d MMM yyyy | EEE d MMM yyyy |
| `date_short` | d MMM | d MMM |
| `date_short_year` | d MMM yyyy | d MMM yyyy |
| `date_month` | MMMM yyyy | MMMM yyyy |
| `date_month_short` | MMM yyyy | MMM yyyy |
| `date_year` | yyyy | yyyy |

## streaks

| Key | English | বাংলা |
|---|---|---|
| `streaks_title` | Streaks | ধারাবাহিকতা |
| `streaks_day_streak_prayers_in_a` | 🔥 %1$s day streak · %2$s prayers in a row | 🔥 %1$s দিন টানা · পরপর %2$sটি নামাজ |
| `streaks_not_marked` | not marked | চিহ্নিত নয় |
| `streaks_prayed_late` | prayed late | দেরিতে আদায় |
| `streaks_prayed_on_time` | prayed on time | সময়মতো আদায় |
| `streaks_could_not_load_your_prayer` | Could not load your prayer tracker | আপনার নামাজ ট্র্যাকার লোড করা যায়নি |

## history

| Key | English | বাংলা |
|---|---|---|
| `history_today` | Today | আজ |
| `history_yesterday` | Yesterday | গতকাল |
| `history_prev` | Previous period | আগের সময়কাল |
| `history_next` | Next period | পরের সময়কাল |
| `history_back_today` | Back to today | আজকের দিনে ফিরে যান |
| `history_vs` | vs %1$s | তুলনা: %1$s |
| `history_vs_yesterday` | yesterday | গতকাল |
| `history_vs_prev_day` | the day before | আগের দিন |
| `history_vs_last_week` | last week | গত সপ্তাহ |
| `history_vs_prev_week` | the week before | আগের সপ্তাহ |
| `history_same_days` | %1$s (same days) | %1$s (একই দিনগুলো) |
| `history_loading` | Loading your history… | আপনার ইতিহাস লোড হচ্ছে… |
| `history_error` | Could not load your history. Your saved logs are unchanged. | আপনার ইতিহাস লোড করা যায়নি। সংরক্ষিত তথ্য অপরিবর্তিত আছে। |
| `history_note` | Only saved worship is shown. Each kind keeps its own unit, and there is no overall score. | শুধু সংরক্ষিত ইবাদত দেখানো হয়। প্রতিটি ধরনের নিজস্ব একক আছে, কোনো সামগ্রিক স্কোর নেই। |

## kpi

| Key | English | বাংলা |
|---|---|---|
| `kpi_fard` | Fard | ফরজ |
| `kpi_sunnah` | Sunnah | সুন্নত |
| `kpi_dhikr` | Dhikr | যিকির |
| `kpi_quran` | Quran | কুরআন |
| `kpi_qada` | Qada | কাযা |
| `kpi_streak` | Streak | ধারা |
| `kpi_best` | Best %1$d | সেরা %1$d |

## sec

| Key | English | বাংলা |
|---|---|---|
| `sec_fard` | Fard prayers | ফরজ নামাজ |
| `sec_sunnah` | Sunnah & nafl | সুন্নত ও নফল |
| `sec_dhikr` | Tasbih & dhikr | তাসবিহ ও যিকির |
| `sec_quran` | Quran | কুরআন |
| `sec_qada` | Qada | কাযা |
| `sec_reminders` | Reminders | রিমাইন্ডার |

## label

| Key | English | বাংলা |
|---|---|---|
| `label_prayed` | prayed | আদায় |
| `label_on_time_n` | %1$s on time | %1$s সময়মতো |
| `label_late_n` | %1$s late | %1$s দেরিতে |
| `label_missed_n` | %1$s missed | %1$s ছুটেছে |
| `label_on_time` | on time | সময়মতো |
| `label_done` | Done | সম্পন্ন |

## sub

| Key | English | বাংলা |
|---|---|---|
| `sub_calendar` | CALENDAR · TAP A DAY TO EDIT | ক্যালেন্ডার · সম্পাদনা করতে দিনে ট্যাপ করুন |
| `sub_year` | YEAR AT A GLANCE | এক নজরে বছর |
| `sub_by_prayer` | BY PRAYER | নামাজ অনুযায়ী |
| `sub_sunnah` | DAILY SUNNAH | দৈনিক সুন্নত |
| `sub_other` | OTHER NAFL & WORSHIP · %1$s | অন্যান্য নফল ও ইবাদত · %1$s |
| `sub_counters` | ALL COUNTERS | সব কাউন্টার |
| `sub_last7` | LAST 7 DAYS | গত ৭ দিন |
| `sub_weekday` | ON TIME BY WEEKDAY (%) | বার অনুযায়ী সময়মতো (%) |
| `sub_related` | RELATED | সম্পর্কিত |
| `sub_daily` | DAILY HISTORY | দৈনিক ইতিহাস |

## streak

| Key | English | বাংলা |
|---|---|---|
| `streak_current` | Current streak | বর্তমান ধারা |
| `streak_best` | Best streak | সেরা ধারা |
| `streak_in_row` | Prayers in a row | টানা নামাজ |
| `streak_full` | Days with all 5 | পাঁচ ওয়াক্ত পূর্ণ দিন |
| `streak_history` | Streak history | ধারাবাহিকতার ইতিহাস |
| `streak_history_hide` | Hide streak history | ধারাবাহিকতার ইতিহাস লুকান |
| `streak_none` | No full days yet. A streak day has all five prayers. | এখনো কোনো পূর্ণ দিন নেই। পাঁচ ওয়াক্ত নামাজ হলে একটি ধারাবাহিক দিন গণনা হয়। |
| `streak_run` | %1$s · %2$s | %1$s · %2$s |
| `streak_more` | Showing the latest %1$d of %2$d | %2$dটির মধ্যে সর্বশেষ %1$dটি দেখানো হচ্ছে |

## quran

| Key | English | বাংলা |
|---|---|---|
| `quran_minutes` | minutes reading | মিনিট তিলাওয়াত |
| `quran_mark` | reading mark | তিলাওয়াতের চিহ্ন |
| `quran_days` | days read | দিন তিলাওয়াত |
| `quran_run` | Longest reading run: %1$s | টানা সবচেয়ে বেশি তিলাওয়াত: %1$s |
| `quran_reminders` | Quran reminders | কুরআন রিমাইন্ডার |
| `quran_detail` | Quran details | কুরআনের বিস্তারিত |
| `quran_reminders_quran_reminders_alarm_sound` | Quran reminders (alarm sound) | কুরআন রিমাইন্ডার (অ্যালার্মের শব্দ) |
| `quran_reminders_quran_reading_reminders` | Quran reading reminders | কুরআন তিলাওয়াতের রিমাইন্ডার |
| `quran_reminders_take_a_moment_to_read` | Take a moment to read, then log it in Streaks → Nafl. | একটু সময় নিয়ে তিলাওয়াত করুন, তারপর ধারাবাহিকতা → নফল-এ লিখে রাখুন। |
| `quran_reminders_time_to_read_quran` | Time to read Quran | কুরআন তিলাওয়াতের সময় হয়েছে |
| `quran_reminders_could_not_schedule_a_quran` | Could not schedule a Quran reminder. Check notification and alarm permissions. | কুরআন রিমাইন্ডার নির্ধারণ করা যায়নি। নোটিফিকেশন ও অ্যালার্মের অনুমতি দেখুন। |

## qada

| Key | English | বাংলা |
|---|---|---|
| `qada_made_up` | made up | আদায় হয়েছে |
| `qada_left` | %1$s left overall | মোট %1$s বাকি |
| `qada_left_finish` | %1$s left overall · done by %2$s at this pace | মোট %1$s বাকি · এই গতিতে শেষ হবে %2$s |
| `qada_none_set` | No qada debt set up yet. | এখনো কোনো কাযা বকেয়া নির্ধারণ করা হয়নি। |
| `qada_separate` | Counted separately from fard prayers. | ফরজ নামাজ থেকে আলাদাভাবে গণনা করা হয়। |
| `qada_detail` | Qada details | কাযার বিস্তারিত |
| `qada_goal` | Daily goal: %1$d | দৈনিক লক্ষ্য: %1$d |
| `qada_see_history` | See charts in History | ইতিহাসে চার্ট দেখুন |
| `qada_reminder_at` | Reminder %1$s | রিমাইন্ডার %1$s |
| `qada_reminder_desc` | At %1$s if the goal isn't met | লক্ষ্য পূরণ না হলে %1$s-এ |
| `qada_made_up_of` | %1$s prayers made up of %2$s | %2$s-এর মধ্যে %1$sটি নামাজ আদায় |
| `qada_goal_left` (one) | %1$d more make-up prayer to reach today's goal of %2$d. | আজকের %2$d-এর লক্ষ্যে পৌঁছাতে আরও %1$dটি কাযা নামাজ বাকি। |
| `qada_goal_left` (other) | %1$d more make-up prayers to reach today's goal of %2$d. | আজকের %2$d-এর লক্ষ্যে পৌঁছাতে আরও %1$dটি কাযা নামাজ বাকি। |
| `qada_reminder_worker_qada_goal` | Qada goal | কাযার লক্ষ্য |
| `qada_count_out_of_range` | count out of range | সংখ্যাটি সীমার বাইরে |
| `qada_future_days_cannot_be_edited` | Future days cannot be edited | ভবিষ্যতের দিন সম্পাদনা করা যায় না |
| `qada_yr` | %1$s yr | %1$s বছর |
| `qada_include_witr` | Include Witr | বিতর অন্তর্ভুক্ত করুন |
| `qada_2_prayers_owed` | 2 · Prayers owed | ২ · বকেয়া নামাজ |
| `qada_fill_counts` | Fill counts | সংখ্যা বসিয়ে দিন |
| `qada_enter_a_period_to_calculate` | Enter a period to calculate. | হিসাব করতে একটি সময়কাল দিন। |
| `qada_days_of_each_prayer` | %1$s days ≈ %2$s → %3$s of each prayer | %1$s দিন ≈ %2$s → প্রতিটি নামাজ %3$sটি |
| `qada_days_to_exclude_per_month` | Days to exclude per month (e.g. menstruation) | প্রতি মাসে বাদ দেওয়ার দিন (যেমন ঋতুস্রাব) |
| `qada_to_yyyy_mm_dd` | To (YYYY-MM-DD) | পর্যন্ত (YYYY-MM-DD) |
| `qada_from_yyyy_mm_dd` | From (YYYY-MM-DD) | থেকে (YYYY-MM-DD) |
| `qada_months` | Months | মাস |
| `qada_years` | Years | বছর |
| `qada_date_range` | Date range | তারিখের পরিসর |
| `qada_years_months` | Years & months | বছর ও মাস |
| `qada_fills_in_the_counts_below` | Fills in the counts below. You can still edit them. | নিচের সংখ্যাগুলো বসিয়ে দেয়। পরেও সম্পাদনা করতে পারবেন। |
| `qada_1_calculate_optional` | 1 · Calculate (optional) | ১ · হিসাব করুন (ঐচ্ছিক) |
| `qada_qada_lets_you_track_prayers` | Qada lets you track prayers you are making up from the past. Work out how many you owe, then log each one as you pray it. | কাযা দিয়ে অতীতের ছুটে যাওয়া নামাজ আদায়ের হিসাব রাখতে পারবেন। কতগুলো বকেয়া আছে হিসাব করুন, তারপর প্রতিটি আদায়ের সাথে সাথে লিখে রাখুন। |
| `qada_make_up_missed_prayers` | Make up missed prayers | ছুটে যাওয়া নামাজ কাযা করুন |
| `qada_enter` | Enter %1$s–%2$s | %1$s–%2$s-এর মধ্যে দিন |
| `qada_hour_of_day_0_23` | Hour of day (0–23) | দিনের ঘণ্টা (০–২৩) |
| `qada_reminder_hour` | Reminder hour | রিমাইন্ডারের ঘণ্টা |
| `qada_reset` | Reset… | রিসেট… |
| `qada_edit_debt` | Edit debt | বকেয়া সম্পাদনা |
| `qada_shared_with_the_tasbih_counter` | Shared with the Tasbih counter's tap haptics | তাসবিহ কাউন্টারের ট্যাপ কম্পনের সাথে একই |
| `qada_tap_vibration` | Tap vibration | ট্যাপে কম্পন |
| `qada_set_a_daily_goal_first` | Set a daily goal first | আগে একটি দৈনিক লক্ষ্য দিন |
| `qada_daily_reminder` | Daily reminder | দৈনিক রিমাইন্ডার |
| `qada_daily_goal` | Daily goal | দৈনিক লক্ষ্য |
| `qada_expand_settings` | Expand settings | সেটিংস খুলুন |
| `qada_collapse_settings` | Collapse settings | সেটিংস গুটিয়ে নিন |
| `qada_vibration_off` | Vibration off | কম্পন বন্ধ |
| `qada_vibration_on` | Vibration on | কম্পন চালু |
| `qada_reminder_off` | Reminder off | রিমাইন্ডার বন্ধ |
| `qada_goal_day` | Goal %1$s/day | লক্ষ্য দিনে %1$s |
| `qada_no_daily_goal` | No daily goal | দৈনিক লক্ষ্য নেই |
| `qada_goal_reminder_debt` | Goal, reminder & debt | লক্ষ্য, রিমাইন্ডার ও বকেয়া |
| `qada_made_up_so_far_of` | Made up so far ≈ %1$s of prayers (5 prayers = 1 day) | এখন পর্যন্ত আদায় ≈ %1$s-এর নামাজ (৫ ওয়াক্ত = ১ দিন) |
| `qada_day_streak` | day streak | দিন টানা |
| `qada_30_days` | 30 days | ৩০ দিন |
| `qada_7_days` | 7 days | ৭ দিন |
| `qada_at_a_day` | at %1$s a day | দিনে %1$s করে |
| `qada_at_this_pace` | at this pace | এই গতিতে |
| `qada_log_to_estimate` | log to estimate | অনুমানের জন্য লিখুন |
| `qada_a_day_now` | a day now | এখন প্রতিদিন |
| `qada_all_recorded_qada_is_complete` | All recorded qada is complete. MashaAllah! | সব কাযা আদায় সম্পন্ন হয়েছে। মাশাআল্লাহ! |
| `qada_one_row_per_day_then` | One row per day, then per month and year: the list stays short however many prayers you log. | প্রতিদিনের জন্য এক সারি, পরে মাস ও বছর অনুযায়ী: যত নামাজই লিখুন, তালিকা ছোট থাকে। |
| `qada_d` | %1$s d ·  | %1$s দিন ·  |
| `qada_edit_day` | Edit day | দিন সম্পাদনা |
| `qada_undo_last` | Undo last | শেষটি বাতিল |
| `qada_changes_save_right_away_and` | Changes save right away and update totals. | পরিবর্তন সঙ্গে সঙ্গে সংরক্ষিত হয় এবং মোট হিসাব হালনাগাদ হয়। |
| `qada_one_more` | One more %1$s | আরও একটি %1$s |
| `qada_one_fewer` | One fewer %1$s | একটি কম %1$s |
| `qada_expand` | Expand | খুলুন |
| `qada_collapse` | Collapse | গুটিয়ে নিন |
| `qada_earlier_folded_by_week_and` | EARLIER · FOLDED BY WEEK AND MONTH | আগের · সপ্তাহ ও মাস অনুযায়ী গোটানো |
| `qada_nothing_logged_yet_tap_1` | Nothing logged yet. Tap +1 above each time you finish a make-up prayer. | এখনো কিছু লেখা হয়নি। প্রতিবার একটি কাযা নামাজ আদায়ের পর ওপরের +১ চাপুন। |
| `qada_made_up_this_week` |  made up · this week %1$s |  আদায় · এই সপ্তাহে %1$s |
| `qada_yesterday` | Yesterday · %1$s | গতকাল · %1$s |
| `qada_today` | Today · %1$s | আজ · %1$s |
| `qada_add` | Add %1$s %2$s | %1$sটি %2$s যোগ করুন |
| `qada_one_more_2` | One more | আরও একটি |
| `qada_one_fewer_2` | One fewer | একটি কম |
| `qada_for_catching_up_a_batch` | For catching up a batch at once. Logged as one entry; one Undo removes it. | একসাথে কয়েকটি যোগ করার জন্য। একটি রেকর্ড হিসেবে লেখা হয়; একবার বাতিল করলেই মুছে যায়। |
| `qada_add_several` | Add several %1$s | কয়েকটি %1$s যোগ করুন |
| `qada_add_one` | Add one %1$s | একটি %1$s যোগ করুন |
| `qada_n` | +N | +কয়েক |
| `qada_left_2` | %1$s left | %1$s বাকি |
| `qada_done_today` | Done today ·  | আজ আদায় ·  |
| `qada_done_today_times` | %1$s done today, %2$s times | %1$s আজ আদায় হয়েছে, %2$s বার |
| `qada_1_full_day_5` | +1 full day (5) | +১ পূর্ণ দিন (৫) |
| `qada_to_goal` | %1$s to goal | লক্ষ্যে বাকি %1$s |
| `qada_goal_reached` | Goal reached | লক্ষ্য পূরণ হয়েছে |
| `qada_today_2` |  today |  আজ |
| `qada_of_today` |  of %1$s today |  / %1$s আজ |
| `qada_prayers_still_to_go` | prayers still to go | নামাজ এখনো বাকি |
| `qada_reset_2` | Reset | রিসেট |
| `qada_this_deletes_your_debt_and` | This deletes your debt and the whole make-up log. It can't be undone. | এতে আপনার বকেয়া ও কাযা আদায়ের পুরো রেকর্ড মুছে যাবে। এটি ফেরানো যাবে না। |
| `qada_reset_qada_tracker` | Reset qada tracker? | কাযা ট্র্যাকার রিসেট করবেন? |
| `qada_last_30_days` | last 30 days | গত ৩০ দিন |
| `qada_pace_finish` | Pace & finish | গতি ও সমাপ্তি |
| `qada_done_owed` | done / owed | আদায় / বকেয়া |
| `qada_progress_by_prayer` | Progress by prayer | নামাজ অনুযায়ী অগ্রগতি |
| `qada_one_row_per_day` | one row per day | প্রতিদিন এক সারি |
| `qada_tap_1_as_often_as` | tap +1 as often as you pray | যতবার আদায় করবেন ততবার +১ চাপুন |
| `qada_log_today` | Log today | আজকের হিসাব |
| `qada_all_qada` | all qada | সব কাযা |
| `qada_overview` | Overview | সারসংক্ষেপ |
| `qada_totals_updated` | Totals updated | মোট হিসাব হালনাগাদ হয়েছে |
| `qada_last_log_removed` | Last log removed | শেষ রেকর্ড মুছে ফেলা হয়েছে |
| `qada_today_3` | %1$s +%2$s · ×%3$s today | %1$s +%2$s · আজ ×%3$s |
| `qada_full_day_logged_prayers` | Full day logged · %1$s prayers | পূর্ণ দিন যোগ হয়েছে · %1$sটি নামাজ |
| `qada_daily_goal_reached_mashaallah` | Daily goal reached · MashaAllah | দৈনিক লক্ষ্য পূরণ হয়েছে · মাশাআল্লাহ |
| `qada_nothing_to_undo` | Nothing to undo | বাতিল করার মতো কিছু নেই |
| `qada_full_day` | Full day | পূর্ণ দিন |
| `qada_could_not_load_your_qada` | Could not load your qada tracker | আপনার কাযা ট্র্যাকার লোড করা যায়নি |
| `qada_undo_caps` | UNDO | বাতিল |
| `qada_today_lower` | today | আজ |

## reminder

| Key | English | বাংলা |
|---|---|---|
| `reminder_daily` | Daily summary | দৈনিক সারাংশ |
| `reminder_weekly` | Weekly summary | সাপ্তাহিক সারাংশ |
| `reminder_daily_sub` | %1$s · opens History on that day | %1$s · সেই দিনের ইতিহাস খুলবে |
| `reminder_weekly_sub` | Sunday %1$s · opens History on that week | রবিবার %1$s · সেই সপ্তাহের ইতিহাস খুলবে |
| `reminder_daily_toggle` | Enable daily summary notification | দৈনিক সারাংশের নোটিফিকেশন চালু করুন |
| `reminder_weekly_toggle` | Enable weekly summary notification | সাপ্তাহিক সারাংশের নোটিফিকেশন চালু করুন |
| `reminder_change_time` | Change time | সময় বদলান |
| `reminder_note` | A snapshot of your day or week so far. Android may delay delivery; weekly reports can catch up within 24 hours after Sunday's time. No internet is needed. | আপনার দিন বা সপ্তাহের এখন পর্যন্ত একটি চিত্র। অ্যান্ড্রয়েড পাঠাতে দেরি করতে পারে; সাপ্তাহিক রিপোর্ট রবিবারের নির্ধারিত সময়ের ২৪ ঘণ্টার মধ্যে আসতে পারে। ইন্টারনেট লাগে না। |
| `reminder_blocked` | Android notifications or this channel are blocked. | অ্যান্ড্রয়েড নোটিফিকেশন বা এই চ্যানেলটি বন্ধ করা আছে। |
| `reminder_open_settings` | Open notification settings | নোটিফিকেশন সেটিংস খুলুন |
| `reminder_denied` | Notifications are blocked. Summary notifications remain off. | নোটিফিকেশন বন্ধ করা আছে। সারাংশের নোটিফিকেশন বন্ধই থাকবে। |

## drill

| Key | English | বাংলা |
|---|---|---|
| `drill_back` | History | ইতিহাস |
| `drill_related_qada` | %1$s qada made up | %1$s কাযা আদায় |
| `drill_related_sunnah` | %1$s Sunnah | %1$s সুন্নত |
| `drill_related_fard` | %1$s fard prayed | %1$s ফরজ আদায় |
| `drill_alarm` | Set %1$s alarm | %1$s অ্যালার্ম দিন |
| `drill_active_days` | active days | সক্রিয় দিন |
| `drill_rate` | %1$d%% of days in this period | এই সময়কালের %1$d%% দিন |
| `drill_streak` | Current streak: %1$s | বর্তমান ধারা: %1$s |
| `drill_show_daily` | Show daily history | দৈনিক ইতিহাস দেখুন |
| `drill_hide_daily` | Hide daily history | দৈনিক ইতিহাস লুকান |
| `drill_target` | Personal daily target: %1$s | ব্যক্তিগত দৈনিক লক্ষ্য: %1$s |
| `drill_free` | Free counting · no daily target | মুক্ত গণনা · দৈনিক লক্ষ্য নেই |
| `drill_quran_minutes` | %1$s minutes | %1$s মিনিট |

## coach

| Key | English | বাংলা |
|---|---|---|
| `coach_more` | More tips | আরও পরামর্শ |
| `coach_less` | Less | কম |
| `coach_private` | Made on your phone from your own logs | আপনার নিজের তথ্য থেকে ফোনেই তৈরি |
| `coach_not_helpful` | Not helpful | কাজে লাগেনি |
| `coach_hide` | Hide coach | পরামর্শক লুকান |
| `coach_show` | Show coach | পরামর্শক দেখুন |
| `coach_welcome` | Welcome. Mark your prayers each day and your coach will reflect on your week here, privately on this phone. | স্বাগতম। প্রতিদিন আপনার নামাজ চিহ্নিত করুন, আপনার পরামর্শক এই ফোনেই গোপনে এখানে আপনার সপ্তাহ নিয়ে পর্যালোচনা করবে। |
| `coach_starting` | May Allah make it easy. Keep marking your prayers; your weekly reflection appears after a few days. | আল্লাহ সহজ করে দিন। নামাজ চিহ্নিত করতে থাকুন; কয়েক দিন পর আপনার সাপ্তাহিক পর্যালোচনা দেখা যাবে। |
| `coach_all` | Alhamdulillah, every fard prayer was prayed this week (%1$d of %2$d). | আলহামদুলিল্লাহ, এই সপ্তাহে প্রতিটি ফরজ নামাজ আদায় হয়েছে (%2$d-এর মধ্যে %1$d)। |
| `coach_strong` | Alhamdulillah, a strong week. You prayed %1$d of %2$d fard. | আলহামদুলিল্লাহ, ভালো একটি সপ্তাহ। আপনি %2$d-এর মধ্যে %1$d ফরজ আদায় করেছেন। |
| `coach_some` | May Allah make it easy. You prayed %1$d of %2$d fard this week, and every prayer counts. | আল্লাহ সহজ করে দিন। এই সপ্তাহে আপনি %2$d-এর মধ্যে %1$d ফরজ আদায় করেছেন, আর প্রতিটি নামাজই মূল্যবান। |
| `coach_perfect` | %1$s was on time all 7 days. | %1$s সাত দিনই সময়মতো হয়েছে। |
| `coach_best` | Your %1$s was your best in 5 weeks. | গত ৫ সপ্তাহের মধ্যে আপনার %1$s এবার সবচেয়ে ভালো ছিল। |
| `coach_best_qada` | qada pace | কাযার গতি |
| `coach_best_quran` | Quran reading | কুরআন তিলাওয়াত |
| `coach_best_sunnah` | Sunnah | সুন্নত |
| `coach_quote` | "The most beloved deeds to Allah are those done consistently, even if small." — Bukhari & Muslim | "আল্লাহর কাছে সবচেয়ে প্রিয় আমল হলো যা নিয়মিত করা হয়, যদিও তা অল্প হয়।" — বুখারি ও মুসলিম |

## tip

| Key | English | বাংলা |
|---|---|---|
| `tip_start_title` | Mark today's prayers | আজকের নামাজ চিহ্নিত করুন |
| `tip_start_body` | Tap each prayer once you've prayed it. A few days are enough for real insights. | প্রতিটি নামাজ আদায়ের পর তাতে ট্যাপ করুন। কয়েক দিনেই কার্যকর পর্যালোচনা পাওয়া যাবে। |
| `tip_start_action` | Open today's tracker | আজকের ট্র্যাকার খুলুন |
| `tip_ontime_title` | Bring %1$s back on time | %1$s আবার সময়মতো আদায় করুন |
| `tip_ontime_drop` | On time on %1$d days, down from %2$d. An alarm before %3$s's iqamah often helps. | %1$d দিন সময়মতো হয়েছে, আগে ছিল %2$d দিন। %3$s নামাজের ইকামতের আগে একটি অ্যালার্ম প্রায়ই সাহায্য করে। |
| `tip_ontime_low` | On time on %1$d of %2$d days. An alarm before %3$s's iqamah often helps. | %2$d দিনের মধ্যে %1$d দিন সময়মতো হয়েছে। %3$s নামাজের ইকামতের আগে একটি অ্যালার্ম প্রায়ই সাহায্য করে। |
| `tip_ontime_action` | Set %1$s alarm | %1$s অ্যালার্ম দিন |
| `tip_missed_title_one` | Make up the missed prayer | ছুটে যাওয়া নামাজটি কাযা করুন |
| `tip_missed_title_many` | Make up %1$d missed prayers | ছুটে যাওয়া %1$dটি নামাজ কাযা করুন |
| `tip_missed_body` | Log missed prayers as qada once prayed, so nothing is left behind. | ছুটে যাওয়া নামাজ আদায়ের পর কাযা হিসেবে লিখে রাখুন, যাতে কিছু বাদ না পড়ে। |
| `tip_qada_action` | Open Qada | কাযা খুলুন |
| `tip_quran_title` | One page after %1$s | %1$s নামাজের পর এক পৃষ্ঠা |
| `tip_quran_title_any` | One page after a prayer | যেকোনো নামাজের পর এক পৃষ্ঠা |
| `tip_quran_drop` | Quran on %1$d days, down from %2$d. | %1$d দিন কুরআন পড়া হয়েছে, আগে ছিল %2$d দিন। |
| `tip_quran_low` | Quran on %1$d of 7 days. | ৭ দিনের মধ্যে %1$d দিন কুরআন পড়া হয়েছে। |
| `tip_quran_anchor` | You're steady at %1$s, so read one page right after it. | %1$s-এ আপনি নিয়মিত, তাই এর ঠিক পরেই এক পৃষ্ঠা পড়ুন। |
| `tip_quran_any` | Pair one page with a prayer you never miss. | যে নামাজ কখনো ছাড়েন না, তার সাথে এক পৃষ্ঠা যুক্ত করুন। |
| `tip_quran_action` | Quran reminders | কুরআন রিমাইন্ডার |
| `tip_sunnah_title` | Return to %1$s | %1$s-এ ফিরে আসুন |
| `tip_sunnah_title_any` | Return to your Sunnah | আপনার সুন্নতে ফিরে আসুন |
| `tip_sunnah_body` | Sunnah rakaat fell from %1$d to %2$d. | সুন্নত রাকাত %1$d থেকে কমে %2$d হয়েছে। |
| `tip_sunnah_linked` | It was missed on the same days as late %1$s. Fix one and you fix both. | যেসব দিনে %1$s দেরিতে হয়েছে, সেসব দিনেই এটি ছুটেছে। একটি ঠিক করলে দুটোই ঠিক হবে। |
| `tip_sunnah_beside` | Pray it right beside the fard, before you get up. | ফরজের সাথে সাথেই, উঠে যাওয়ার আগে এটি আদায় করুন। |
| `tip_nafl_action` | Open Nafl | নফল খুলুন |
| `tip_dhikr_title` | Keep a small daily dhikr | প্রতিদিন অল্প যিকির রাখুন |
| `tip_dhikr_body` | Even 33 SubhanAllah after one prayer keeps the habit alive. | এক ওয়াক্ত নামাজের পর ৩৩ বার সুবহানাল্লাহও অভ্যাসটি বাঁচিয়ে রাখে। |
| `tip_dhikr_action` | Open counters | কাউন্টার খুলুন |
| `tip_goal_title` | Set a small daily qada goal | ছোট একটি দৈনিক কাযা লক্ষ্য নিন |
| `tip_goal_body` | A goal of a few prayers a day turns %1$s into a steady, reachable plan. | দিনে কয়েকটি নামাজের লক্ষ্য %1$s-কে একটি স্থির ও অর্জনযোগ্য পরিকল্পনায় পরিণত করে। |

## nafl

| Key | English | বাংলা |
|---|---|---|
| `nafl_see_history` | See your nafl history | আপনার নফলের ইতিহাস দেখুন |
| `nafl_item_fajr_before` | Before Fajr | ফজরের আগে |
| `nafl_item_dhuhr_before` | Before Dhuhr | যোহরের আগে |
| `nafl_item_dhuhr_after` | After Dhuhr | যোহরের পরে |
| `nafl_item_maghrib_after` | After Maghrib | মাগরিবের পরে |
| `nafl_item_isha_after` | After Isha | এশার পরে |
| `nafl_item_asr_before` | Before Asr | আসরের আগে |
| `nafl_item_witr` | Witr | বিতর |
| `nafl_item_quran` | Quran reading | কুরআন তিলাওয়াত |
| `nafl_item_tahajjud` | Tahajjud | তাহাজ্জুদ |
| `nafl_item_dhikr` | Tasbih / dhikr | তাসবিহ / যিকির |
| `nafl_item_ruqyah` | Ruqyah | রুকইয়াহ |
| `nafl_item_duha` | Duha | চাশত (দুহা) |
| `nafl_item_istighfar` | Istighfar | ইস্তিগফার |
| `nafl_item_salawat` | Durud / Salawat | দরুদ |
| `nafl_item_subhanallah` | SubhanAllah | সুবহানাল্লাহ |
| `nafl_item_alhamdulillah` | Alhamdulillah | আলহামদুলিল্লাহ |
| `nafl_item_allahuakbar` | Allahu Akbar | আল্লাহু আকবার |
| `nafl_item_lailaha` | La ilaha illallah | লা ইলাহা ইল্লাল্লাহ |
| `nafl_daily_sunnah` | %1$s · daily Sunnah | %1$s · দৈনিক সুন্নত |
| `nafl_optional_slot` | %1$s · optional slot | %1$s · ঐচ্ছিক |
| `nafl_count_target` | %1$s / %2$s daily target | %1$s / %2$s দৈনিক লক্ষ্য |
| `nafl_counted` | %1$s counted | %1$s গণনা হয়েছে |
| `nafl_db_this_counter_is_hidden_or` | This counter is hidden or unavailable | এই কাউন্টারটি লুকানো বা পাওয়া যাচ্ছে না |
| `nafl_db_counter_not_found` | Counter not found | কাউন্টার পাওয়া যায়নি |
| `nafl_a_reminder_already_exists_at` | A reminder already exists at this time | এই সময়ে আগেই একটি রিমাইন্ডার আছে |
| `nafl_you_can_set_up_to` | You can set up to 12 reminders | সর্বোচ্চ ১২টি রিমাইন্ডার দেওয়া যায় |
| `nafl_limit_reached_50_custom_items` | Limit reached (50 custom items) | সীমা শেষ (৫০টি নিজস্ব আইটেম) |
| `nafl_unknown_worship_item` | Unknown worship item | অজানা ইবাদতের আইটেম |
| `nafl_future_days_cannot_be_logged` | Future days cannot be logged | ভবিষ্যতের দিনের জন্য লেখা যায় না |
| `nafl_save` | Save | সংরক্ষণ করুন |
| `nafl_enter_an_hour_from_1` | Enter an hour from 1 to 12 and minute from 0 to 59. | ঘণ্টা ১ থেকে ১২ এবং মিনিট ০ থেকে ৫৯-এর মধ্যে দিন। |
| `nafl_sound_uses_the_android_default` | Sound uses the Android default alarm tone once. Manage volume and channels in Notification settings. | শব্দ হিসেবে অ্যান্ড্রয়েডের ডিফল্ট অ্যালার্ম টোন একবার বাজে। ভলিউম ও চ্যানেল নোটিফিকেশন সেটিংসে নিয়ন্ত্রণ করুন। |
| `nafl_use_alarm_sound` | Use alarm sound | অ্যালার্মের শব্দ ব্যবহার করুন |
| `nafl_enable_reminder` | Enable reminder | রিমাইন্ডার চালু করুন |
| `nafl_minute_0_59` | Minute (0–59) | মিনিট (০–৫৯) |
| `nafl_hour_1_12` | Hour (1–12) | ঘণ্টা (১–১২) |
| `nafl_daily_time_12_hour_clock` | Daily time (12-hour clock). Reminders start off. | দৈনিক সময় (১২ ঘণ্টার ঘড়ি)। রিমাইন্ডার শুরুতে বন্ধ থাকে। |
| `nafl_quran_reading_reminder` | Quran reading reminder | কুরআন তিলাওয়াতের রিমাইন্ডার |
| `nafl_changing_type_or_target_keeps` | Changing type or target keeps all previous counts. | ধরন বা লক্ষ্য বদলালেও আগের সব গণনা থেকে যায়। |
| `nafl_daily_target_optional` | Daily target (optional) | দৈনিক লক্ষ্য (ঐচ্ছিক) |
| `nafl_daily_checkbox_manual_count` | Daily checkbox / manual count | দৈনিক চেকবক্স / নিজে লেখা গণনা |
| `nafl_tap_counter_counts_persist_each` | Tap counter · counts persist each day | ট্যাপ কাউন্টার · প্রতিদিনের গণনা সংরক্ষিত থাকে |
| `nafl_counter_item` | Counter item | কাউন্টার আইটেম |
| `nafl_name` | Name | নাম |
| `nafl_rename_item` | Rename item | আইটেমের নাম বদলান |
| `nafl_add_custom_item` | Add custom item | নিজস্ব আইটেম যোগ করুন |
| `nafl_enter_a_valid_count_up` | Enter a valid count, up to 10000 pages and 1440 minutes. | সঠিক সংখ্যা দিন, সর্বোচ্চ ১০০০০ পৃষ্ঠা ও ১৪৪০ মিনিট। |
| `nafl_pages_minutes_do_not_check` | Pages/minutes do not check Completed automatically. | পৃষ্ঠা/মিনিট দিলে নিজে থেকে সম্পন্ন চিহ্নিত হয় না। |
| `nafl_minutes_optional` | Minutes (optional) | মিনিট (ঐচ্ছিক) |
| `nafl_pages_optional` | Pages (optional) | পৃষ্ঠা (ঐচ্ছিক) |
| `nafl_count_0_10000` | Count (0–10000) | সংখ্যা (০–১০০০০) |
| `nafl_count_0_1000000` | Count (0–1000000) | সংখ্যা (০–১০০০০০০) |
| `nafl_completed` | Completed | সম্পন্ন |
| `nafl_edit` | Edit | সম্পাদনা |
| `nafl_edit_2` | Edit %1$s | %1$s সম্পাদনা করুন |
| `nafl_logged` | %1$s logged | %1$s লেখা হয়েছে |
| `nafl_pages_min` | %1$s pages · %2$s min | %1$s পৃষ্ঠা · %2$s মিনিট |
| `nafl_mark` | Mark %1$s | %1$s চিহ্নিত করুন |
| `nafl_count` | Count | গুনুন |
| `nafl_notification_settings` | Notification settings | নোটিফিকেশন সেটিংস |
| `nafl_notifications_are_blocked_allow_them` | Notifications are blocked. Allow them in Android settings to receive reminders. | নোটিফিকেশন বন্ধ আছে। রিমাইন্ডার পেতে অ্যান্ড্রয়েড সেটিংসে অনুমতি দিন। |
| `nafl_delivery_follows_your_device_time` | Delivery follows your device time zone and Android notification settings. Without exact-alarm access it may be delayed. Alarm sound is a notification sound, not a full-screen or continuous alarm. | রিমাইন্ডার আপনার ডিভাইসের টাইম জোন ও অ্যান্ড্রয়েডের নোটিফিকেশন সেটিংস অনুসরণ করে। নির্দিষ্ট সময়ের অ্যালার্মের অনুমতি না থাকলে দেরি হতে পারে। অ্যালার্মের শব্দ একটি নোটিফিকেশন শব্দ, পূর্ণ স্ক্রিন বা একটানা অ্যালার্ম নয়। |
| `nafl_add_reminder` | Add reminder | রিমাইন্ডার যোগ করুন |
| `nafl_no_reminders_set` | No reminders set | কোনো রিমাইন্ডার নেই |
| `nafl_delete` | Delete | মুছুন |
| `nafl_enable_quran_reminder_at` | Enable Quran reminder at %1$s | %1$s-এর কুরআন রিমাইন্ডার চালু করুন |
| `nafl_notification_tap_to_edit` | Notification · tap to edit | নোটিফিকেশন · সম্পাদনা করতে ট্যাপ করুন |
| `nafl_alarm_sound_tap_to_edit` | Alarm sound · tap to edit | অ্যালার্মের শব্দ · সম্পাদনা করতে ট্যাপ করুন |
| `nafl_off_by_default_choose_one` | Off by default. Choose one or more daily times; notification-style unless alarm sound is enabled. | ডিফল্টভাবে বন্ধ। এক বা একাধিক দৈনিক সময় বেছে নিন; অ্যালার্মের শব্দ চালু না করলে সাধারণ নোটিফিকেশন আসবে। |
| `nafl_more_green_more_items_completed` | More green = more items completed. Zero is not a judgement. | যত বেশি সবুজ, তত বেশি আইটেম সম্পন্ন। শূন্য মানে কোনো বিচার নয়। |
| `nafl_worship_items` | worship items | ইবাদত |
| `nafl_tap_a_past_day_to` | Tap a past day to log. Intensity = completed worship items; blank = not tracked yet. | লিখতে আগের কোনো দিনে ট্যাপ করুন। রঙের গাঢ়ত্ব = সম্পন্ন ইবাদত; ফাঁকা = এখনো ট্র্যাক হয়নি। |
| `nafl_calendar` | Calendar | ক্যালেন্ডার |
| `nafl_customize_worship` | Customize worship | ইবাদতের তালিকা সাজান |
| `nafl_check_off_a_deed_count` | Check off a deed. Count opens today’s tasbih; Edit can backfill counts. Quran pages and minutes are optional. | আমল চিহ্নিত করুন। গুনুন চাপলে আজকের তাসবিহ খুলবে; সম্পাদনা দিয়ে আগের গণনা যোগ করা যায়। কুরআনের পৃষ্ঠা ও মিনিট ঐচ্ছিক। |
| `nafl_other_worship` | Other worship | অন্যান্য ইবাদত |
| `nafl_optional_slots_never_increase_the` | Optional slots never increase the 12-rakaat total. Witr and other practices vary; customize to suit yours. | ঐচ্ছিক আইটেম ১২ রাকাতের মোট হিসাব বাড়ায় না। বিতর ও অন্যান্য আমল ভিন্ন হতে পারে; নিজের মতো সাজিয়ে নিন। |
| `nafl_12_rakaat_2_before_fajr` | 12 rakaat: 2 before Fajr, 4 + 2 Dhuhr, 2 after Maghrib, 2 after Isha | ১২ রাকাত: ফজরের আগে ২, যোহরে ৪ + ২, মাগরিবের পরে ২, এশার পরে ২ |
| `nafl_daily_sunnah_2` | Daily Sunnah | দৈনিক সুন্নত |
| `nafl_next_logging_day` | Next logging day | পরের দিন |
| `nafl_previous_logging_day` | Previous logging day | আগের দিন |
| `nafl_a_private_space_for_optional` | A private space for optional worship. Every effort counts. | নফল ইবাদতের জন্য একটি ব্যক্তিগত জায়গা। প্রতিটি চেষ্টাই মূল্যবান। |
| `nafl_small_deeds_steady_habits` | Small deeds, steady habits | ছোট আমল, স্থায়ী অভ্যাস |
| `nafl_sunnah_rakaat` | Sunnah rakaat | সুন্নত রাকাত |
| `nafl_show` | Show %1$s | %1$s দেখান |
| `nafl_hide_items_without_losing_history` | Hide items without losing history. Tap a name to rename it. | ইতিহাস না হারিয়ে আইটেম লুকান। নাম বদলাতে নামে ট্যাপ করুন। |
| `nafl_notifications_are_not_allowed_the` | Notifications are not allowed. The Quran reminder remains off. | নোটিফিকেশনের অনুমতি নেই। কুরআন রিমাইন্ডার বন্ধ থাকবে। |
| `nafl_loading_optional_worship` | Loading optional worship… | নফল ইবাদত লোড হচ্ছে… |
| `nafl_could_not_load_optional_worship` | Could not load optional worship. Your saved history is unchanged. | নফল ইবাদত লোড করা যায়নি। আপনার সংরক্ষিত ইতিহাস অপরিবর্তিত আছে। |
| `nafl_please_check_the_entered_value` | Please check the entered value | দেওয়া মানটি যাচাই করুন |
| `nafl_could_not_load_your_nafl` | Could not load your Nafl tracker. Tap Retry; your saved history has not been deleted. | আপনার নফল ট্র্যাকার লোড করা যায়নি। আবার চেষ্টা করুন চাপুন; আপনার সংরক্ষিত ইতিহাস মুছে যায়নি। |

## calc

| Key | English | বাংলা |
|---|---|---|
| `calc_authority_of_dubai_uae` | Authority of Dubai (UAE) | দুবাই কর্তৃপক্ষ (সংযুক্ত আরব আমিরাত) |
| `calc_muslim_world_league` | Muslim World League | মুসলিম ওয়ার্ল্ড লিগ |
| `calc_umm_al_qura_makkah` | Umm al-Qura, Makkah | উম্মুল কুরা, মক্কা |
| `calc_egyptian_general_authority` | Egyptian General Authority | মিশরীয় সাধারণ কর্তৃপক্ষ |
| `calc_university_of_islamic_sciences_karachi` | University of Islamic Sciences, Karachi | ইউনিভার্সিটি অব ইসলামিক সায়েন্সেস, করাচি |
| `calc_isna_north_america` | ISNA (North America) | ইসনা (উত্তর আমেরিকা) |
| `calc_kuwait` | Kuwait | কুয়েত |
| `calc_qatar` | Qatar | কাতার |
| `calc_gulf_region` | Gulf Region | উপসাগরীয় অঞ্চল |
| `calc_singapore_malaysia` | Singapore / Malaysia | সিঙ্গাপুর / মালয়েশিয়া |
| `calc_diyanet_turkey` | Diyanet, Turkey | দিয়ানেত, তুরস্ক |
| `calc_institute_of_geophysics_tehran` | Institute of Geophysics, Tehran | ইনস্টিটিউট অব জিওফিজিক্স, তেহরান |
| `calc_moonsighting_committee` | Moonsighting Committee | চাঁদ দেখা কমিটি |

## color

| Key | English | বাংলা |
|---|---|---|
| `color_green` | Green | সবুজ |
| `color_gold` | Gold | সোনালি |
| `color_teal` | Teal | টিল |
| `color_blue` | Blue | নীল |
| `color_purple` | Purple | বেগুনি |
| `color_pink` | Pink | গোলাপি |
| `color_orange` | Orange | কমলা |
| `color_white` | White | সাদা |

## hijri

| Key | English | বাংলা |
|---|---|---|
| `hijri_month_1` | Muharram | মহররম |
| `hijri_month_2` | Safar | সফর |
| `hijri_month_3` | Rabi' al-Awwal | রবিউল আউয়াল |
| `hijri_month_4` | Rabi' al-Thani | রবিউস সানি |
| `hijri_month_5` | Jumada al-Ula | জমাদিউল আউয়াল |
| `hijri_month_6` | Jumada al-Akhirah | জমাদিউস সানি |
| `hijri_month_7` | Rajab | রজব |
| `hijri_month_8` | Sha'ban | শাবান |
| `hijri_month_9` | Ramadan | রমজান |
| `hijri_month_10` | Shawwal | শাওয়াল |
| `hijri_month_11` | Dhu al-Qi'dah | জিলকদ |
| `hijri_month_12` | Dhu al-Hijjah | জিলহজ |
| `hijri_format` | %1$s %2$s %3$s AH | %1$s %2$s %3$s হিজরি |

## holiday

| Key | English | বাংলা |
|---|---|---|
| `holiday_islamic_new_year` | Islamic New Year | হিজরি নববর্ষ |
| `holiday_ashura` | Ashura | আশুরা |
| `holiday_mawlid_an_nabi` | Mawlid an-Nabi | ঈদে মিলাদুন্নবী |
| `holiday_isra_and_mi_raj` | Isra and Mi'raj | শবে মেরাজ |
| `holiday_mid_sha_ban` | Mid-Sha'ban | শবে বরাত |
| `holiday_first_day_of_ramadan` | First day of Ramadan | রমজানের প্রথম দিন |
| `holiday_laylat_al_qadr_27th` | Laylat al-Qadr (27th) | লাইলাতুল কদর (২৭তম) |
| `holiday_eid_al_fitr` | Eid al-Fitr | ঈদুল ফিতর |
| `holiday_day_of_arafah` | Day of Arafah | আরাফার দিন |
| `holiday_eid_al_adha` | Eid al-Adha | ঈদুল আযহা |

## sound

| Key | English | বাংলা |
|---|---|---|
| `sound_adhan_full_default` | Adhan (full) | আযান (পূর্ণ) |
| `sound_system_alarm` | System alarm sound | সিস্টেম অ্যালার্মের শব্দ |
| `sound_adhan_full` | Adhan (full, ~2.5 min) | আযান (পূর্ণ, প্রায় ২.৫ মিনিট) |
| `sound_adhan_short` | Adhan (short, ~40 s) | আযান (সংক্ষিপ্ত, প্রায় ৪০ সেকেন্ড) |
| `sound_chime` | Gentle chime | মৃদু সুর |
| `sound_custom` | Custom sound | নিজস্ব শব্দ |
| `sound_ringtone` | Ringtone | রিংটোন |

## update

| Key | English | বাংলা |
|---|---|---|
| `update_rate_limit_in` | GitHub rate limit reached. Try again in about %1$s min. | গিটহাবের অনুরোধের সীমা শেষ। প্রায় %1$s মিনিট পর আবার চেষ্টা করুন। |
| `update_rate_limit_later` | GitHub rate limit reached. Try again later. | গিটহাবের অনুরোধের সীমা শেষ। পরে আবার চেষ্টা করুন। |
| `update_install_failed_detail` | Install failed: %1$s | ইনস্টল ব্যর্থ হয়েছে: %1$s |
| `update_size` | %1$s MB | %1$s এমবি |
| `update_progress_size` | %1$s / %2$s MB | %1$s / %2$s এমবি |
| `update_version_beta` | Version %1$s (beta) | সংস্করণ %1$s (বিটা) |
| `update_version` | Version %1$s | সংস্করণ %1$s |
| `update_available_beta` | Update available: %1$s (beta) | আপডেট পাওয়া যাচ্ছে: %1$s (বিটা) |
| `update_available_version` | Update available: %1$s | আপডেট পাওয়া যাচ্ছে: %1$s |
| `update_download_worker_android_couldn_t_start_th` | Android couldn't start the background download. Open the app and tap Update to retry. | অ্যান্ড্রয়েড ব্যাকগ্রাউন্ড ডাউনলোড শুরু করতে পারেনি। অ্যাপ খুলে আবার চেষ্টা করতে আপডেট চাপুন। |
| `update_download_worker_preparing_verified_downlo` | Preparing verified download… | যাচাইকৃত ডাউনলোড প্রস্তুত হচ্ছে… |
| `update_download_worker_kb` | %1$s%% · %2$s / %3$s KB | %1$s%% · %2$s / %3$s কেবি |
| `update_download_worker_downloading_prayer_app_up` | Downloading prayer app update | Prayer App আপডেট ডাউনলোড হচ্ছে |
| `update_manager_install_failed` | Install failed | ইনস্টল ব্যর্থ হয়েছে |
| `update_manager_not_enough_storage_to_install` | Not enough storage to install the update. | আপডেট ইনস্টলের জন্য যথেষ্ট জায়গা নেই। |
| `update_manager_install_blocked_this_update_is` | Install blocked: this update is signed with a different key. Uninstall the current app (e.g. a debug build) and install from GitHub once. | ইনস্টল আটকানো হয়েছে: এই আপডেটটি ভিন্ন কী দিয়ে স্বাক্ষরিত। বর্তমান অ্যাপটি (যেমন ডিবাগ বিল্ড) আনইনস্টল করে একবার গিটহাব থেকে ইনস্টল করুন। |
| `update_manager_install_cancelled` | Install cancelled | ইনস্টল বাতিল হয়েছে |
| `update_manager_checksum_changed_since_download_d` | Checksum changed since download. Download the update again. | ডাউনলোডের পর চেকসাম বদলে গেছে। আপডেটটি আবার ডাউনলোড করুন। |
| `update_manager_checksum_redirected_to_an_untrust` | checksum redirected to an untrusted address | চেকসাম অবিশ্বস্ত ঠিকানায় পাঠানো হয়েছে |
| `update_manager_http` | HTTP %1$s | HTTP %1$s |
| `update_manager_untrusted_checksum_url` | untrusted checksum URL | অবিশ্বস্ত চেকসাম লিংক |
| `update_manager_couldn_t_save_the_update` | Couldn't save the update | আপডেট সংরক্ষণ করা যায়নি |
| `update_manager_the_downloaded_apk_failed_verific` | The downloaded APK failed verification. | ডাউনলোড করা APK যাচাইয়ে ব্যর্থ হয়েছে। |
| `update_manager_checksum_mismatch_the_download_is` | Checksum mismatch: the download is corrupt or was tampered with. | চেকসাম মেলেনি: ডাউনলোডটি নষ্ট বা পরিবর্তিত হয়েছে। |
| `update_manager_size_mismatch_got_of_bytes` | Size mismatch (got %1$s of %2$s bytes). Please retry. | আকার মেলেনি (%2$s বাইটের মধ্যে %1$s পাওয়া গেছে)। আবার চেষ্টা করুন। |
| `update_manager_the_update_file_is_unexpectedly` | The update file is unexpectedly large. Download stopped. | আপডেট ফাইলটি অপ্রত্যাশিতভাবে বড়। ডাউনলোড থামানো হয়েছে। |
| `update_manager_download_failed_http` | Download failed (HTTP %1$s) | ডাউনলোড ব্যর্থ হয়েছে (HTTP %1$s) |
| `update_manager_download_restarted_please_try_aga` | Download restarted, please try again | ডাউনলোড আবার শুরু হয়েছে, অনুগ্রহ করে আবার চেষ্টা করুন |
| `update_manager_download_was_redirected_to_an` | Download was redirected to an untrusted address. | ডাউনলোড অবিশ্বস্ত ঠিকানায় পাঠানো হয়েছে। |
| `update_manager_the_update_file_is_unexpectedly_2` | The update file is unexpectedly large. Not downloading. | আপডেট ফাইলটি অপ্রত্যাশিতভাবে বড়। ডাউনলোড করা হচ্ছে না। |
| `update_manager_refusing_to_download_from_an` | Refusing to download from an untrusted address. | অবিশ্বস্ত ঠিকানা থেকে ডাউনলোড করা হবে না। |
| `update_manager_no_releases_published_yet` | no releases published yet | এখনো কোনো রিলিজ প্রকাশিত হয়নি |
| `update_manager_empty_cache` | empty cache | ক্যাশ খালি |
| `update_manager_download_failed_tap_update_to` | Download failed. Tap Update to retry. | ডাউনলোড ব্যর্থ হয়েছে। আবার চেষ্টা করতে আপডেট চাপুন। |
| `update_manager_download_paused_by_the_network` | Download paused by the network; it will retry when connected. | নেটওয়ার্কের কারণে ডাউনলোড থেমে আছে; সংযোগ পেলে আবার চেষ্টা করবে। |
| `update_manager_couldn_t_start_background_downloa` | Couldn't start background download. Tap Update to retry. | ব্যাকগ্রাউন্ড ডাউনলোড শুরু করা যায়নি। আবার চেষ্টা করতে আপডেট চাপুন। |
| `update_manager_couldn_t_read_release_info` | Couldn't read release info. | রিলিজের তথ্য পড়া যায়নি। |
| `update_manager_couldn_t_reach_github` | Couldn't reach GitHub (%1$s). | গিটহাবে পৌঁছানো যায়নি (%1$s)। |
| `update_manager_you_re_offline_check_your` | You're offline. Check your connection and try again. | আপনি অফলাইনে আছেন। সংযোগ দেখে আবার চেষ্টা করুন। |
| `update_manager_github_rate_limit_reached` | GitHub rate limit reached | গিটহাবের অনুরোধের সীমা শেষ |
| `update_security_the_update_is_signed_with` | The update is signed with a different key. Not installing. | আপডেটটি ভিন্ন কী দিয়ে স্বাক্ষরিত। ইনস্টল করা হচ্ছে না। |
| `update_security_couldn_t_read_the_apk` | Couldn't read the APK signature. Not installing. | APK-এর স্বাক্ষর পড়া যায়নি। ইনস্টল করা হচ্ছে না। |
| `update_security_the_downloaded_apk_is_not` | The downloaded APK is not newer than the installed version (versionCode %1$s ≤ %2$s). | ডাউনলোড করা APK ইনস্টল করা সংস্করণের চেয়ে নতুন নয় (versionCode %1$s ≤ %2$s)। |
| `update_security_the_downloaded_apk_is_a` | The downloaded APK is a different app (%1$s). Not installing. | ডাউনলোড করা APK ভিন্ন একটি অ্যাপ (%1$s)। ইনস্টল করা হচ্ছে না। |
| `update_security_the_downloaded_file_is_not` | The downloaded file is not a valid APK. | ডাউনলোড করা ফাইলটি বৈধ APK নয়। |
| `update_ui_release_notes` | Release notes | রিলিজ নোট |
| `update_ui_get_pre_release_builds_from` | Get pre-release builds from GitHub | গিটহাব থেকে প্রি-রিলিজ বিল্ড নিন |
| `update_ui_include_beta_releases` | Include beta releases | বিটা রিলিজ অন্তর্ভুক্ত করুন |
| `update_ui_check_only_on_unmetered_networks` | Check only on unmetered networks | শুধু সীমাহীন নেটওয়ার্কে খুঁজুন |
| `update_ui_wi_fi_only` | Wi-Fi only | শুধু ওয়াই-ফাই |
| `update_ui_on_app_resume_5_minute` | On app resume (5-minute throttle) and about every 15 minutes when connected | অ্যাপে ফিরলে (৫ মিনিটের ব্যবধান) এবং সংযোগ থাকলে প্রায় প্রতি ১৫ মিনিটে |
| `update_ui_auto_check_for_updates` | Auto-check for updates | স্বয়ংক্রিয়ভাবে আপডেট খুঁজুন |
| `update_ui_download_install` | Download & install | ডাউনলোড ও ইনস্টল |
| `update_ui_retry_download` | Retry download | আবার ডাউনলোড করুন |
| `update_ui_installing_confirm_in_the_system` | Installing… confirm in the system dialog | ইনস্টল হচ্ছে… সিস্টেম ডায়ালগে নিশ্চিত করুন |
| `update_ui_install_update` | Install update | আপডেট ইনস্টল করুন |
| `update_ui_pause` | Pause | বিরতি |
| `update_ui_full_release_notes` | Full release notes | পূর্ণ রিলিজ নোট |
| `update_ui_check_for_updates` | Check for updates | আপডেট খুঁজুন |
| `update_ui_you_re_on_the_latest` | You're on the latest version | আপনি সর্বশেষ সংস্করণ ব্যবহার করছেন |
| `update_ui_checking_github` | Checking GitHub… | গিটহাবে খোঁজা হচ্ছে… |
| `update_ui_not_checked_yet` | Not checked yet | এখনো খোঁজা হয়নি |
| `update_ui_last_checked` | Last checked %1$s | সর্বশেষ খোঁজা হয়েছে %1$s |
| `update_ui_build` | %1$s (build %2$s) | %1$s (বিল্ড %2$s) |
| `update_ui_current_version` | Current version | বর্তমান সংস্করণ |
| `update_ui_updates` | Updates | আপডেট |
| `update_ui_view` | View | দেখুন |
| `update_ui_downloading` | Downloading… | ডাউনলোড হচ্ছে… |
| `update_ui_update_available` | Update available | আপডেট পাওয়া যাচ্ছে |
| `update_worker_ready_to_install` | Ready to install: %1$s | ইনস্টলের জন্য প্রস্তুত: %1$s |
| `update_worker_tap_update_to_download_and` | Tap Update to download and install, or open Today for details. | ডাউনলোড ও ইনস্টল করতে আপডেট চাপুন, অথবা বিস্তারিত জানতে আজ খুলুন। |
| `update_worker_download_verified_tap_update_to` | Download verified. Tap Update to install. | ডাউনলোড যাচাই হয়েছে। ইনস্টল করতে আপডেট চাপুন। |
| `update_worker_available_updates_and_installation` | Available updates and installation progress | উপলব্ধ আপডেট ও ইনস্টলের অগ্রগতি |
| `update_worker_app_updates` | App updates | অ্যাপ আপডেট |
| `update_no_checksum` | This release has no valid SHA-256 checksum, so it can't be verified. Not installing. | এই রিলিজে বৈধ SHA-256 চেকসাম নেই, তাই যাচাই করা যাচ্ছে না। ইনস্টল করা হচ্ছে না। |

## backup

| Key | English | বাংলা |
|---|---|---|
| `backup_summary_version` | Database v%1$s · format v%2$s | ডেটাবেস v%1$s · ফরম্যাট v%2$s |
| `backup_summary_range` | Date range: %1$s — %2$s | তারিখের পরিসর: %1$s — %2$s |
| `backup_summary_none` | none | নেই |
| `backup_table_prayer_log` | prayer_log | নামাজের রেকর্ড |
| `backup_table_qada_debt` | qada_debt | কাযার বকেয়া |
| `backup_table_qada_entry` | qada_entry | কাযা আদায়ের রেকর্ড |
| `backup_table_qada_config` | qada_config | কাযা সেটিংস |
| `backup_table_nafl_item` | nafl_item | নফলের তালিকা |
| `backup_table_nafl_log` | nafl_log | নফলের রেকর্ড |
| `backup_table_quran_reminder` | quran_reminder | কুরআন রিমাইন্ডার |
| `backup_saved_one` | Saved in %1$s location · on this phone. | %1$sটি স্থানে সংরক্ষিত · এই ফোনে। |
| `backup_saved_many` | Saved in %1$s locations · this phone + chosen folder. | %1$sটি স্থানে সংরক্ষিত · এই ফোন + নির্বাচিত ফোল্ডার। |
| `backup_codec_missing_preferences` | Missing preferences | সেটিংস পাওয়া যায়নি |
| `backup_codec_orphan_worship_log` | Orphan worship log | অসংযুক্ত ইবাদতের রেকর্ড |
| `backup_codec_duplicate_record` | Duplicate %1$s record | একই %1$s রেকর্ড একাধিকবার আছে |
| `backup_codec_out_of_range` | Out of range %1$s.%2$s | সীমার বাইরে %1$s.%2$s |
| `backup_codec_invalid` | Invalid %1$s.%2$s | অবৈধ %1$s.%2$s |
| `backup_codec_invalid_columns` | Invalid %1$s columns | %1$s-এর কলাম অবৈধ |
| `backup_codec_too_many_backup_rows` | Too many backup rows | ব্যাকআপে অতিরিক্ত রেকর্ড আছে |
| `backup_codec_backup_is_missing_a_table` | Backup is missing a table | ব্যাকআপে একটি টেবিল নেই |
| `backup_codec_unknown_table` | Unknown table | অজানা টেবিল |
| `backup_codec_unsupported_database_version` | Unsupported database version | অসমর্থিত ডেটাবেস সংস্করণ |
| `backup_codec_unsupported_backup_format_version` | Unsupported backup format version | অসমর্থিত ব্যাকআপ ফরম্যাট সংস্করণ |
| `backup_codec_not_a_prayer_app_backup` | Not a Prayer App backup | এটি Prayer App-এর ব্যাকআপ নয় |
| `backup_codec_backup_exceeds_32_mb` | Backup exceeds 32 MB | ব্যাকআপ ৩২ এমবির বেশি |
| `backup_phone_snapshot_saved_folder_copy` | Phone snapshot saved; folder copy failed: %1$s | ফোনে স্ন্যাপশট সংরক্ষিত; ফোল্ডারে কপি ব্যর্থ: %1$s |
| `backup_could_not_restore_coach_settings` | Could not restore coach settings | পরামর্শকের সেটিংস ফিরিয়ে আনা যায়নি |
| `backup_could_not_restore_counter_settings` | Could not restore counter settings | কাউন্টারের সেটিংস ফিরিয়ে আনা যায়নি |
| `backup_choose_a_document_folder` | Choose a document folder | একটি ডকুমেন্ট ফোল্ডার বেছে নিন |
| `backup_could_not_save_backup_status` | Could not save backup status | ব্যাকআপের অবস্থা সংরক্ষণ করা যায়নি |
| `backup_folder_unavailable_choose_the_folder` | Folder unavailable. Choose the folder again. | ফোল্ডারটি পাওয়া যাচ্ছে না। ফোল্ডারটি আবার বেছে নিন। |
| `backup_copy_saved_but_its_receipt` | Copy saved, but its receipt could not be recorded | কপি সংরক্ষিত হয়েছে, কিন্তু তার তথ্য লেখা যায়নি |
| `backup_custom_sound_is_too_large` | Custom sound is too large for a JSON backup | নিজস্ব শব্দটি JSON ব্যাকআপের জন্য অনেক বড় |
| `backup_chosen_document_folder` | Chosen document folder | নির্বাচিত ডকুমেন্ট ফোল্ডার |
| `backup_cancel` | Cancel | বাতিল |
| `backup_restore_now` | Restore now | এখনই ফিরিয়ে আনুন |
| `backup_replace_removes_current_data_and` | Replace removes current data and settings, then restores this file. A safety snapshot is saved first. | প্রতিস্থাপন করলে বর্তমান তথ্য ও সেটিংস মুছে এই ফাইল থেকে ফিরিয়ে আনা হবে। আগে একটি নিরাপত্তা স্ন্যাপশট সংরক্ষণ করা হয়। |
| `backup_merge_keeps_current_settings_newer` | Merge keeps current settings, newer prayer marks and larger daily counts. Separate Qada events are combined without doubling identical entries. | একত্র করলে বর্তমান সেটিংস, নতুন নামাজের চিহ্ন ও বড় দৈনিক গণনা রাখা হয়। আলাদা কাযা রেকর্ড যুক্ত হয়, একই রেকর্ড দুবার গণনা হয় না। |
| `backup_replace` | Replace | প্রতিস্থাপন |
| `backup_merge` | Merge | একত্র করুন |
| `backup_widget_appearance_is_included_but` | Widget appearance is included, but launcher placements and external ringtone permissions may need reconfiguration. | উইজেটের চেহারা অন্তর্ভুক্ত আছে, তবে লঞ্চারে উইজেটের অবস্থান ও বাইরের রিংটোনের অনুমতি আবার ঠিক করতে হতে পারে। |
| `backup_review_backup` | Review backup | ব্যাকআপ যাচাই করুন |
| `backup_backups_are_unencrypted_personal_json` | Backups are unencrypted personal JSON files (up to 32 MB, including custom audio). Save them only to trusted storage. Android may delay scheduled work; cloud backup depends on device settings, network and quota. No Google Drive sign-in is required. | ব্যাকআপ হলো এনক্রিপশনবিহীন ব্যক্তিগত JSON ফাইল (নিজস্ব অডিওসহ সর্বোচ্চ ৩২ এমবি)। শুধু বিশ্বস্ত জায়গায় সংরক্ষণ করুন। অ্যান্ড্রয়েড নির্ধারিত কাজ দেরিতে চালাতে পারে; ক্লাউড ব্যাকআপ ডিভাইসের সেটিংস, নেটওয়ার্ক ও কোটার ওপর নির্ভর করে। গুগল ড্রাইভে সাইন ইন লাগে না। |
| `backup_export_copy` | Export copy | কপি এক্সপোর্ট করুন |
| `backup_restore` | Restore | ফিরিয়ে আনুন |
| `backup_no_snapshots_yet_take_one` | No snapshots yet. Take one now, or Android will run the daily job when permitted. | এখনো কোনো স্ন্যাপশট নেই। এখনই একটি নিন, অথবা অনুমতি পেলে অ্যান্ড্রয়েড দৈনিক কাজটি চালাবে। |
| `backup_view_saved_phone_snapshots` | View %1$s saved phone snapshots | ফোনে সংরক্ষিত %1$sটি স্ন্যাপশট দেখুন |
| `backup_hide_phone_snapshots` | Hide phone snapshots | ফোনের স্ন্যাপশট লুকান |
| `backup_restore_from_snapshot` | Restore from snapshot | স্ন্যাপশট থেকে ফিরিয়ে আনুন |
| `backup_import_backup` | Import backup | ব্যাকআপ ইমপোর্ট করুন |
| `backup_export_backup` | Export backup | ব্যাকআপ এক্সপোর্ট করুন |
| `backup_last_backup_export_snapshot` | Last backup export / snapshot: %1$s | সর্বশেষ ব্যাকআপ এক্সপোর্ট / স্ন্যাপশট: %1$s |
| `backup_recovery_options` | Recovery options | পুনরুদ্ধারের উপায় |
| `backup_open_device_backup_settings` | Open device backup settings | ডিভাইসের ব্যাকআপ সেটিংস খুলুন |
| `backup_android_schedules_cloud_device_backup` | Android schedules cloud/device backup. This app cannot confirm its last successful upload. A local snapshot is not cloud confirmation. | ক্লাউড/ডিভাইস ব্যাকআপ অ্যান্ড্রয়েড নির্ধারণ করে। সর্বশেষ সফল আপলোড এই অ্যাপ নিশ্চিত করতে পারে না। স্থানীয় স্ন্যাপশট ক্লাউডের নিশ্চয়তা নয়। |
| `backup_not_reported_to_this_app` | Not reported to this app | এই অ্যাপকে জানানো হয় না |
| `backup_last_successful_android_backup` | Last successful Android backup | সর্বশেষ সফল অ্যান্ড্রয়েড ব্যাকআপ |
| `backup_android_auto_backup_android_managed` | Android Auto Backup · Android managed | অ্যান্ড্রয়েড অটো ব্যাকআপ · অ্যান্ড্রয়েড পরিচালিত |
| `backup_working` | Working… | কাজ চলছে… |
| `backup_saves_on_this_phone_your` | Saves on this phone + your chosen folder | এই ফোন + আপনার নির্বাচিত ফোল্ডারে সংরক্ষণ করে |
| `backup_saves_a_verified_copy_on` | Saves a verified copy on this phone | এই ফোনে একটি যাচাইকৃত কপি সংরক্ষণ করে |
| `backup_take_snapshot_now` | Take snapshot now | এখনই স্ন্যাপশট নিন |
| `backup_disable_folder_auto_export` | Disable folder auto-export | ফোল্ডারে স্বয়ংক্রিয় এক্সপোর্ট বন্ধ করুন |
| `backup_choose_automatic_export_folder` | Choose automatic export folder | স্বয়ংক্রিয় এক্সপোর্টের ফোল্ডার বেছে নিন |
| `backup_folder_copies_survive_uninstall_grant` | Folder copies survive uninstall. Grant access again after reinstalling. | আনইনস্টলের পরও ফোল্ডারের কপি থেকে যায়। আবার ইনস্টলের পর নতুন করে অনুমতি দিন। |
| `backup_copy_failed_phone_snapshots_are` | Copy failed: %1$s. Phone snapshots are kept. Re-select the folder to renew access. | কপি ব্যর্থ হয়েছে: %1$s। ফোনের স্ন্যাপশট রাখা আছে। অনুমতি নবায়ন করতে ফোল্ডারটি আবার বেছে নিন। |
| `backup_no_verified_folder_copy_recorded` | No verified folder copy recorded | ফোল্ডারে কোনো যাচাইকৃত কপির তথ্য নেই |
| `backup_last_verified_copy` | Last verified copy · %1$s | সর্বশেষ যাচাইকৃত কপি · %1$s |
| `backup_not_configured` | Not configured | নির্ধারিত নয় |
| `backup_your_chosen_folder` | Your chosen folder | আপনার নির্বাচিত ফোল্ডার |
| `backup_7_daily_snapshots_plus_recovery` | 7 daily snapshots plus recovery points before imports and database upgrades. Phone copies are removed on uninstall. | ৭টি দৈনিক স্ন্যাপশট এবং ইমপোর্ট ও ডেটাবেস আপগ্রেডের আগের পুনরুদ্ধার পয়েন্ট। আনইনস্টল করলে ফোনের কপি মুছে যায়। |
| `backup_no_local_snapshot_recorded_yet` | No local snapshot recorded yet | এখনো কোনো স্থানীয় স্ন্যাপশট নেই |
| `backup_saved` | Saved · %1$s | সংরক্ষিত · %1$s |
| `backup_on_this_phone` | On this phone | এই ফোনে |
| `backup_your_prayer_logs_qada_nafl` | Your prayer logs, Qada, Nafl, counters and all app/widget settings are included. Streaks are recalculated from the logs. | আপনার নামাজের রেকর্ড, কাযা, নফল, কাউন্টার এবং অ্যাপ ও উইজেটের সব সেটিংস অন্তর্ভুক্ত। ধারাবাহিকতা রেকর্ড থেকে আবার হিসাব করা হয়। |
| `backup_know_what_is_saved_know` | Know what is saved. Know where. | কী সংরক্ষিত, কোথায় সংরক্ষিত — জেনে নিন। |
| `backup_back` | Back | ফিরে যান |
| `backup_backup_restore` | Backup & restore | ব্যাকআপ ও পুনরুদ্ধার |
| `backup_not_yet_recorded` | Not yet recorded | এখনো রেকর্ড হয়নি |
| `backup_snapshots_folder_copy_could_not_be` | Folder copy could not be verified; the phone snapshot is safe | ফোল্ডারের কপি যাচাই করা যায়নি; ফোনের স্ন্যাপশট নিরাপদ আছে |
| `backup_snapshots_could_not_verify_the_folder` | Could not verify the folder copy | ফোল্ডারের কপি যাচাই করা যায়নি |
| `backup_snapshots_folder_copy_is_too_large` | Folder copy is too large | ফোল্ডারের কপি অনেক বড় |
| `backup_snapshots_could_not_write_backup_folder` | Could not write backup folder | ব্যাকআপ ফোল্ডারে লেখা যায়নি |
| `backup_snapshots_could_not_create_backup_in` | Could not create backup in selected folder | নির্বাচিত ফোল্ডারে ব্যাকআপ তৈরি করা যায়নি |
| `backup_snapshots_snapshot_saved_but_its_status` | Snapshot saved, but its status could not be recorded | স্ন্যাপশট সংরক্ষিত হয়েছে, কিন্তু তার অবস্থা লেখা যায়নি |
| `backup_snapshots_backup_could_not_be_verified` | Backup could not be verified on disk | ডিস্কে ব্যাকআপ যাচাই করা যায়নি |
| `backup_snapshots_backup_storage_unavailable` | Backup storage unavailable | ব্যাকআপের স্টোরেজ পাওয়া যাচ্ছে না |
| `backup_folder_auto_export_disabled_phone` | Folder auto-export disabled. Phone snapshots remain enabled. | ফোল্ডারে স্বয়ংক্রিয় এক্সপোর্ট বন্ধ হয়েছে। ফোনের স্ন্যাপশট চালু থাকবে। |
| `backup_saving_and_verifying_both_copies` | Saving and verifying both copies… | দুটি কপি সংরক্ষণ ও যাচাই হচ্ছে… |
| `backup_disabling_folder_export` | Disabling folder export… | ফোল্ডার এক্সপোর্ট বন্ধ হচ্ছে… |
| `backup_saving_and_verifying_snapshot` | Saving and verifying snapshot… | স্ন্যাপশট সংরক্ষণ ও যাচাই হচ্ছে… |
| `backup_saved_in_1_location_on` | Saved in 1 location · on this phone. Folder copy failed: %1$s | ১টি স্থানে সংরক্ষিত · এই ফোনে। ফোল্ডারে কপি ব্যর্থ: %1$s |
| `backup_data_restored_alarms_rescheduled_and` | Data restored; alarms rescheduled and widgets refreshed. | তথ্য ফিরিয়ে আনা হয়েছে; অ্যালার্ম আবার নির্ধারিত ও উইজেট রিফ্রেশ হয়েছে। |
| `backup_data_restored_some_reminders_widgets` | Data restored. Some reminders/widgets need a refresh; open their settings. | তথ্য ফিরিয়ে আনা হয়েছে। কিছু রিমাইন্ডার/উইজেট রিফ্রেশ করা দরকার; সেগুলোর সেটিংস খুলুন। |
| `backup_select_a_backup_first` | Select a backup first | আগে একটি ব্যাকআপ বেছে নিন |
| `backup_saving_recovery_point_and_restoring` | Saving recovery point and restoring… | পুনরুদ্ধার পয়েন্ট সংরক্ষণ করে ফিরিয়ে আনা হচ্ছে… |
| `backup_cannot_read_selected_document` | Cannot read selected document | নির্বাচিত ডকুমেন্ট পড়া যাচ্ছে না |
| `backup_reading_and_validating_backup` | Reading and validating backup… | ব্যাকআপ পড়া ও যাচাই হচ্ছে… |
| `backup_backup_exported_successfully_keep_this` | Backup exported successfully. Keep this personal file somewhere safe. | ব্যাকআপ সফলভাবে এক্সপোর্ট হয়েছে। এই ব্যক্তিগত ফাইলটি নিরাপদ জায়গায় রাখুন। |
| `backup_cannot_write_selected_document` | Cannot write selected document | নির্বাচিত ডকুমেন্টে লেখা যাচ্ছে না |
| `backup_exporting_backup` | Exporting backup… | ব্যাকআপ এক্সপোর্ট হচ্ছে… |
| `backup_could_not_open_document_picker` | Could not open document picker: %1$s | ডকুমেন্ট বাছাইয়ের উইন্ডো খোলা যায়নি: %1$s |
| `backup_backup_operation_failed` | Backup operation failed: %1$s | ব্যাকআপের কাজ ব্যর্থ হয়েছে: %1$s |
| `backup_please_try_again` | please try again | আবার চেষ্টা করুন |
| `backup_invalid_widget_style` | Invalid widget style | উইজেটের স্টাইল অবৈধ |
| `backup_invalid_sound_name` | Invalid custom sound name | নিজস্ব শব্দের নাম অবৈধ |

## city

| Key | English | বাংলা |
|---|---|---|
| `city_near` | Near %1$s | %1$s এলাকার কাছে |
| `city_sharjah` | Sharjah | শারজাহ |
| `city_search_use_these_coordinates` | Use these coordinates | এই স্থানাঙ্ক ব্যবহার করুন |
| `city_search_longitude` | Longitude | দ্রাঘিমাংশ |
| `city_search_latitude` | Latitude | অক্ষাংশ |
| `city_search_selected` | Selected | নির্বাচিত |
| `city_search_no_city_found_try_another` | No city found. Try another spelling or enter coordinates below. | কোনো শহর পাওয়া যায়নি। অন্য বানানে চেষ্টা করুন বা নিচে স্থানাঙ্ক দিন। |
| `city_search_city_list_unavailable_use_automatic` | City list unavailable. Use Automatic location or enter coordinates below. | শহরের তালিকা পাওয়া যাচ্ছে না। স্বয়ংক্রিয় অবস্থান ব্যবহার করুন বা নিচে স্থানাঙ্ক দিন। |
| `city_search_e_g_sylhet_or_springfield` | e.g. Sylhet, or "Springfield, US" | ইংরেজিতে লিখুন, যেমন Sylhet বা "Springfield, US" |
| `city_search_search_cities_worldwide` | Search cities worldwide | বিশ্বের শহর খুঁজুন |

## tasbih

| Key | English | বাংলা |
|---|---|---|
| `tasbih_target_reached` | %1$s / %2$s · Target reached ✓ | %1$s / %2$s · লক্ষ্য পূরণ হয়েছে ✓ |
| `tasbih_daily_target` | %1$s / %2$s · daily target | %1$s / %2$s · দৈনিক লক্ষ্য |
| `tasbih_daily_total` | %1$s · daily total | %1$s · দিনের মোট |
| `tasbih_activity_both_volume_keys_add_one` | Both volume keys add one while this screen is open. Targets give a distinct vibration. Counts are stored on your device, per day. | এই স্ক্রিন খোলা থাকলে দুটি ভলিউম বাটনই এক যোগ করে। লক্ষ্য পূরণে আলাদা কম্পন হয়। গণনা প্রতিদিনের হিসেবে আপনার ডিভাইসে সংরক্ষিত থাকে। |
| `tasbih_activity_count_with_volume_keys` | Count with volume keys | ভলিউম বাটন দিয়ে গুনুন |
| `tasbih_activity_tap_haptics` | Tap haptics | ট্যাপে কম্পন |
| `tasbih_activity_switch_counter` | Switch counter | কাউন্টার বদলান |
| `tasbih_activity_confirm_reset` | Confirm reset | রিসেট নিশ্চিত করুন |
| `tasbih_activity_remove_taps_from_this_session` | Remove %1$s taps from this session? Daily history is otherwise kept. | এই সেশনের %1$sটি ট্যাপ মুছবেন? বাকি দৈনিক ইতিহাস থেকে যাবে। |
| `tasbih_activity_session_reset_removes_only_this` | Session: %1$s · Reset removes only this session's net taps, not widget taps or earlier counts. A new session starts after closing this screen or restarting the process. | সেশন: %1$s · রিসেট শুধু এই সেশনের ট্যাপ মোছে, উইজেটের ট্যাপ বা আগের গণনা নয়। এই স্ক্রিন বন্ধ করলে বা অ্যাপ আবার চালু হলে নতুন সেশন শুরু হয়। |
| `tasbih_activity_reset_session` | Reset session | সেশন রিসেট |
| `tasbih_activity_undo_1` | Undo / −1 | ফিরিয়ে নিন / −১ |
| `tasbih_activity_no_daily_target_every_tap` | No daily target · every tap is saved. | দৈনিক লক্ষ্য নেই · প্রতিটি ট্যাপ সংরক্ষিত হয়। |
| `tasbih_activity_each_lap_your_daily_total` | Each lap = %1$s. Your daily total keeps growing after the target. | প্রতি চক্র = %1$s। লক্ষ্যের পরও দিনের মোট বাড়তে থাকে। |
| `tasbih_activity_tap_1` | TAP +1 | ট্যাপ +১ |
| `tasbih_activity_free_count` | Free count | মুক্ত গণনা |
| `tasbih_activity_of` | of %1$s | %1$s-এর মধ্যে |
| `tasbih_activity_complete` | ×%1$s complete | ×%1$s সম্পন্ন |
| `tasbih_activity_count_today_tap_to_add` | Count %1$s, %2$s today. Tap to add one | %1$s গুনুন, আজ %2$s। এক যোগ করতে ট্যাপ করুন |
| `tasbih_activity_no_enabled_counters_add_or` | No enabled counters. Add or enable a counter in Streaks → Nafl → Customize worship. | কোনো চালু কাউন্টার নেই। ধারাবাহিকতা → নফল → ইবাদতের তালিকা সাজান থেকে কাউন্টার যোগ বা চালু করুন। |
| `tasbih_activity_loading_counters` | Loading counters… | কাউন্টার লোড হচ্ছে… |
| `tasbih_activity_tasbih` | Tasbih | তাসবিহ |
| `tasbih_could_not_load_counters_reopen` | Could not load counters. Reopen this screen to retry; saved counts are unchanged. | কাউন্টার লোড করা যায়নি। আবার চেষ্টা করতে এই স্ক্রিনটি পুনরায় খুলুন; সংরক্ষিত গণনা অপরিবর্তিত আছে। |

## iqamah

| Key | English | বাংলা |
|---|---|---|
| `iqamah_value` | Iqamah %1$s | ইকামত %1$s |
| `iqamah_next_day` |  (+1 day) |  (+১ দিন) |
| `iqamah_fixed_iqamah_times_before_adhan` | Fixed iqamah times before adhan are skipped (Isha may roll to the next day). Full alarms use the ALARM stream and Android's alarm-clock scheduling; notification permission, battery and exact-alarm settings still apply. | আযানের আগের নির্দিষ্ট ইকামতের সময় বাদ দেওয়া হয় (এশা পরের দিনে যেতে পারে)। পূর্ণ অ্যালার্ম অ্যালার্ম চ্যানেল ও অ্যান্ড্রয়েডের অ্যালার্ম ঘড়ির সময়সূচি ব্যবহার করে; নোটিফিকেশনের অনুমতি, ব্যাটারি ও নির্দিষ্ট অ্যালার্মের সেটিংস প্রযোজ্য থাকে। |
| `iqamah_lock_screen_stop_button_like` | Lock-screen Stop button, like the adhan alarm | আযান অ্যালার্মের মতো লক স্ক্রিনে থামানোর বাটন |
| `iqamah_full_screen_alarm` | Full-screen alarm | পূর্ণ স্ক্রিন অ্যালার্ম |
| `iqamah_loop_until_stop_or_the` | Loop until Stop or the time limit | থামানো বা সময়সীমা পর্যন্ত বারবার বাজবে |
| `iqamah_repeat_sound` | Repeat sound | শব্দ পুনরাবৃত্তি |
| `iqamah_s` | %1$s s | %1$s সেকেন্ড |
| `iqamah_stop_after` | Stop after | যতক্ষণ পর থামবে |
| `iqamah_volume` | Volume | ভলিউম |
| `iqamah_plays_on_the_alarm_stream` | Plays on the alarm stream at the volume below | নিচের ভলিউমে অ্যালার্ম চ্যানেলে বাজে |
| `iqamah_preview_iqamah_alarm` | Preview iqamah alarm | ইকামত অ্যালার্ম শুনুন |
| `iqamah_stop_preview` | Stop preview | নমুনা থামান |
| `iqamah_pick_any_system_sound` | Pick any system sound | যেকোনো সিস্টেম শব্দ বেছে নিন |
| `iqamah_ringtone_alarm` | Ringtone / alarm… | রিংটোন / অ্যালার্ম… |
| `iqamah_iqamah_alarm_sound` | Iqamah alarm sound | ইকামত অ্যালার্মের শব্দ |
| `iqamah_quiet_notification` | Quiet notification | শান্ত নোটিফিকেশন |
| `iqamah_alarm_volume` | Alarm volume | অ্যালার্ম ভলিউম |
| `iqamah_full_alarm_sound` | Full alarm sound | পূর্ণ অ্যালার্মের শব্দ |
| `iqamah_custom_minutes_before` | Custom minutes before | নিজের মতো কত মিনিট আগে |
| `iqamah_separate_friday_opt_in` | Separate Friday opt-in | শুক্রবারের জন্য আলাদাভাবে চালু করুন |
| `iqamah_before_jumu_ah_alarm` | Before-Jumu'ah alarm | জুমআর আগের অ্যালার্ম |
| `iqamah_fixed_clock_time_am_pm` | Fixed clock time · AM / PM | নির্দিষ্ট সময় · পূর্বাহ্ণ / অপরাহ্ণ |
| `iqamah_jumu_ah_at` | Jumu'ah at %1$s | জুমআ %1$s-এ |
| `iqamah_min` | %1$s min | %1$s মিনিট |
| `iqamah_after_dhuhr_adhan` | After Dhuhr adhan | যোহরের আযানের পরে |
| `iqamah_clock_time_or_minutes_after` | Clock time or minutes after Dhuhr adhan | ঘড়ির সময় অথবা যোহরের আযানের কত মিনিট পরে |
| `iqamah_fixed_jumu_ah_time` | Fixed Jumu'ah time | জুমআর নির্দিষ্ট সময় |
| `iqamah_replaces_friday_dhuhr_iqamah_only` | Replaces Friday Dhuhr iqamah only | শুধু শুক্রবারের যোহরের ইকামতের বদলে |
| `iqamah_jumu_ah_override` | Jumu'ah override | জুমআর আলাদা সময় |
| `iqamah_friday_jumu_ah_optional` | Friday Jumu'ah (optional) | শুক্রবারের জুমআ (ঐচ্ছিক) |
| `iqamah_quiet_notification_uses_notification_volu` | Quiet notification · uses notification volume | শান্ত নোটিফিকেশন · নোটিফিকেশনের ভলিউম ব্যবহার করে |
| `iqamah_alarm_volume_plays_the_iqamah` | Alarm volume · plays the iqamah sound below until stopped | অ্যালার্ম ভলিউম · না থামানো পর্যন্ত নিচের ইকামতের শব্দ বাজে |
| `iqamah_off_by_default_separate_from` | Off by default · separate from the prayer-start adhan | ডিফল্টভাবে বন্ধ · ওয়াক্ত শুরুর আযান থেকে আলাদা |
| `iqamah_today_iqamah` | Today: iqamah %1$s%2$s | আজ: ইকামত %1$s%2$s |
| `iqamah_today_iqamah_alarm` | Today: iqamah %1$s%2$s · alarm %3$s | আজ: ইকামত %1$s%2$s · অ্যালার্ম %3$s |
| `iqamah_time_is_before_adhan_today` | Time is before adhan today: no iqamah alarm will fire. | আজ সময়টি আযানের আগে পড়েছে: কোনো ইকামত অ্যালার্ম বাজবে না। |
| `iqamah_after_adhan` | After adhan | আযানের পরে |
| `iqamah_tap_to_set_am_pm` | Tap to set · AM / PM | নির্ধারণ করতে ট্যাপ করুন · পূর্বাহ্ণ / অপরাহ্ণ |
| `iqamah_minutes_after_adhan` | Minutes after adhan | আযানের কত মিনিট পরে |
| `iqamah_fixed_clock_time` | Fixed clock time | নির্দিষ্ট ঘড়ির সময় |
| `iqamah_two_separate_alerts_per_prayer` | Two separate alerts per prayer: the adhan alarm at prayer start (Settings › Notifications) and an optional before-iqamah alarm here. Iqamah times follow the adjusted start time from Settings › Calculation. | প্রতি নামাজে দুটি আলাদা সতর্কতা: ওয়াক্ত শুরুতে আযান অ্যালার্ম (সেটিংস › নোটিফিকেশন) এবং এখানে ঐচ্ছিক ইকামতের আগের অ্যালার্ম। ইকামতের সময় সেটিংস › হিসাব পদ্ধতির সমন্বিত শুরুর সময় অনুসরণ করে। |
| `iqamah_display_on_times_today_does` | Display on Times / Today; does not enable alarms | সময়সূচি / আজ-এ দেখায়; অ্যালার্ম চালু করে না |
| `iqamah_show_iqamah_times` | Show iqamah times | ইকামতের সময় দেখান |
| `iqamah_at_iqamah` | At iqamah | ইকামতের সময় |
| `iqamah_min_before` | %1$s min before | %1$s মিনিট আগে |

## settings

| Key | English | বাংলা |
|---|---|---|
| `settings_city_auto` | %1$s (auto) | %1$s (স্বয়ংক্রিয়) |
| `settings_invalid_iqamah_sound` | Invalid iqamah sound | ইকামতের শব্দ অবৈধ |
| `settings_invalid_iqamah_play_limit` | Invalid iqamah play limit | ইকামতের শব্দের সময়সীমা অবৈধ |
| `settings_invalid_iqamah_volume` | Invalid iqamah volume | ইকামতের ভলিউম অবৈধ |
| `settings_invalid_language` | Invalid language | ভাষা অবৈধ |
| `settings_invalid_fixed_start_time` | Invalid fixed start time | নির্দিষ্ট শুরুর সময় অবৈধ |
| `settings_invalid_start_adjustment` | Invalid start adjustment | শুরুর সময়ের সমন্বয় অবৈধ |
| `settings_invalid_summary_time` | Invalid summary time | সারাংশের সময় অবৈধ |
| `settings_invalid_settings_type` | Invalid settings type: %1$s | সেটিংসের ধরন অবৈধ: %1$s |
| `settings_prayer_app` | Prayer App %1$s | Prayer App %1$s |
| `settings_themes_transparency_sizes_spacing` | Themes, transparency, sizes, spacing | থিম, স্বচ্ছতা, আকার, ফাঁকা জায়গা |
| `settings_widget_studio` | Widget studio | উইজেট স্টুডিও |
| `settings_widgets` | Widgets | উইজেট |
| `settings_about_updates_onboarding_reset` | About, updates, onboarding, reset | পরিচিতি, আপডেট, প্রাথমিক সেটআপ, রিসেট |
| `settings_export_import_and_automatic_snapshots` | Export, import and automatic snapshots | এক্সপোর্ট, ইমপোর্ট ও স্বয়ংক্রিয় স্ন্যাপশট |
| `settings_system` | System | সিস্টেম |
| `settings_device` | Device | ডিভাইস |
| `settings_iqama` | Iqama | ইকামত |
| `settings_24_hour_hijri_abbreviations_count` | 24-hour, hijri, abbreviations, count-up | ২৪ ঘণ্টা, হিজরি, সংক্ষিপ্ত নাম, অতিবাহিত সময় |
| `settings_per_prayer_mode_full_screen` | Per-prayer mode, full-screen, snooze, reminders | প্রতি নামাজের ধরন, পূর্ণ স্ক্রিন, পরে বাজানো, রিমাইন্ডার |
| `settings_prayer_alerts_adhan` | Prayer alerts & adhan | নামাজের সতর্কতা ও আযান |
| `settings_notification` | Notification | নোটিফিকেশন |
| `settings_location_unavailable_try_again_outdoors` | Location unavailable – try again outdoors or pick a city | অবস্থান পাওয়া যাচ্ছে না – বাইরে গিয়ে আবার চেষ্টা করুন বা একটি শহর বেছে নিন |
| `settings_location_permission_not_granted` | Location permission not granted | অবস্থানের অনুমতি দেওয়া হয়নি |
| `settings_location_unchanged` | Location unchanged | অবস্থান অপরিবর্তিত |
| `settings_location_set_to` | Location set to %1$s | অবস্থান নির্ধারিত হয়েছে: %1$s |
| `settings_could_not_read_that_audio` | Could not read that audio file | অডিও ফাইলটি পড়া যায়নি |
| `settings_could_not_read_settings` | Could not read settings | সেটিংস পড়া যায়নি |

## adhan

| Key | English | বাংলা |
|---|---|---|
| `adhan_service_dua_after_the_adhan` | Dua after the adhan | আযানের পরের দোয়া |
| `adhan_service_iqamah` | Iqamah – %1$s | ইকামত – %1$s |
| `adhan_service_iqamah_in_min` | Iqamah in %1$s min | %1$s মিনিট পর ইকামত |
| `adhan_service_iqamah_is_starting` | Iqamah is starting | ইকামত শুরু হচ্ছে |
| `adhan_service_snooze_min` | Snooze %1$s min | %1$s মিনিট পরে |
| `adhan_service_stop` | Stop | থামান |
| `adhan_service_it_s_time_for_prayer` | It's time for prayer | নামাজের সময় হয়েছে |
| `adhan_service_playing_selected_sound` | Playing selected sound | নির্বাচিত শব্দ বাজছে |
| `adhan_service_adhan` | Adhan | আযান |
| `adhan_service_iqamah_2` | Iqamah – %1$s · %2$s | ইকামত – %1$s · %2$s |
| `adhan_service_sound_preview` | Sound preview | শব্দের নমুনা |
| `adhan_service_iqamah_alarm_preview` | Iqamah alarm preview | ইকামত অ্যালার্মের নমুনা |

## alarm

| Key | English | বাংলা |
|---|---|---|
| `alarm_activity_snooze` | Snooze | পরে বাজান |
| `alarm_activity_iqamah_is_coming_up` | Iqamah is coming up | ইকামতের সময় ঘনিয়ে এসেছে |
| `alarm_activity_prayer` | Prayer | নামাজ |
| `alarm_receiver_iqamah_in_min` | Iqamah – %1$s in %2$s min | ইকামত – %1$s, %2$s মিনিট পর |
| `alarm_receiver_iqamah_now` | Iqamah – %1$s now | ইকামত – %1$s এখন |
| `alarm_receiver_prayed` | Prayed ✓ | আদায় করেছি ✓ |
| `alarm_receiver_it_s_time_for` | It's time for %1$s | এখন %1$s |
| `alarm_receiver_iqama_in_min` | Iqama in %1$s min | %1$s মিনিট পর ইকামত |
| `alarm_receiver_iqama_countdown` | Iqama countdown – %1$s | ইকামতের কাউন্টডাউন – %1$s |
| `alarm_receiver_iqamah_at` | Iqamah at %1$s | ইকামত %1$s-এ |
| `alarm_receiver_at` | %1$s at %2$s | %1$s %2$s-এ |
| `alarm_receiver_in_min` | %1$s in %2$s min | %2$s মিনিট পর %1$s |

## notifications

| Key | English | বাংলা |
|---|---|---|
| `notifications_shown_while_the_before_iqamah` | Shown while the before-iqamah alarm plays, and used as a loud fallback. | ইকামতের আগের অ্যালার্ম বাজার সময় দেখানো হয় এবং বিকল্প উচ্চ সতর্কতা হিসেবে ব্যবহৃত হয়। |
| `notifications_before_iqamah_alarm` | Before-iqamah alarm | ইকামতের আগের অ্যালার্ম |
| `notifications_iqama_countdown` | Iqama countdown | ইকামতের কাউন্টডাউন |
| `notifications_pre_prayer_reminders` | Pre-prayer reminders | নামাজের আগের রিমাইন্ডার |
| `notifications_prayer_time_silent` | Prayer time (silent) | নামাজের সময় (নীরব) |
| `notifications_prayer_time_beep` | Prayer time (beep) | নামাজের সময় (বিপ) |
| `notifications_shown_while_the_adhan_plays` | Shown while the adhan plays. Sound is played by the app, not the channel. | আযান বাজার সময় দেখানো হয়। শব্দ অ্যাপ নিজে বাজায়, চ্যানেল নয়। |
| `notifications_adhan_playing` | Adhan (playing) | আযান (বাজছে) |

## stats

| Key | English | বাংলা |
|---|---|---|
| `stats_prayers_were_late_try_setting` | %1$s prayers were late. Try setting adhan reminders. | %1$sটি নামাজ দেরিতে হয়েছে। আযানের রিমাইন্ডার দিয়ে দেখুন। |
| `stats_same_completion_as_last` | Same completion as last %1$s. | গত %1$s-এর মতোই আদায় হয়েছে। |
| `stats_down_points_from_last` | Down %1$s points from last %2$s. | গত %2$s-এর চেয়ে %1$s পয়েন্ট কম। |
| `stats_up_points_from_last_keep` | Up %1$s points from last %2$s. Keep going! | গত %2$s-এর চেয়ে %1$s পয়েন্ট বেশি। চালিয়ে যান! |
| `stats_is_your_most_punctual_prayer` | %1$s is your most punctual prayer (%2$s%% on time). | %1$s আপনার সবচেয়ে সময়নিষ্ঠ নামাজ (%2$s%% সময়মতো)। |
| `stats_no_missed_prayers_this_mashaallah` | No missed prayers this %1$s. MashaAllah! | এই %1$s-এ কোনো নামাজ ছোটেনি। মাশাআল্লাহ! |
| `stats_you_miss_most_often_times` | You miss %1$s most often (%2$s times this %3$s). | %1$s সবচেয়ে বেশি ছুটে যায় (এই %3$s-এ %2$s বার)। |

## onboarding

| Key | English | বাংলা |
|---|---|---|
| `onboarding_not_allowed` | Not allowed | অনুমতি নেই |
| `onboarding_allowed` | Allowed | অনুমতি আছে |
| `onboarding_start` | Start | শুরু করুন |
| `onboarding_next` | Next | পরবর্তী |
| `onboarding_skip_setup` | Skip setup | সেটআপ এড়িয়ে যান |
| `onboarding_skip` | Skip | এড়িয়ে যান |
| `onboarding_mark_prayers_from_the_prayers` | Mark prayers from the Prayers tab or the tracker widget to build your streak. | ধারাবাহিকতা গড়তে নামাজ ট্যাব বা ট্র্যাকার উইজেট থেকে নামাজ চিহ্নিত করুন। |
| `onboarding_add_a_widget_long_press` | Add a widget: long-press your home screen → Widgets → Prayer App. There are six styles, each fully customisable – or open Settings → Widget studio. | উইজেট যোগ করুন: হোম স্ক্রিনে চেপে ধরুন → উইজেট → Prayer App। ছয়টি ধরন আছে, প্রতিটি পুরোপুরি সাজানো যায় – অথবা সেটিংস → উইজেট স্টুডিও খুলুন। |
| `onboarding_you_re_all_set` | You're all set | সব প্রস্তুত |
| `onboarding_show_an_alarm_screen_over` | Show an alarm screen over the lock screen | লক স্ক্রিনের ওপর অ্যালার্ম স্ক্রিন দেখান |
| `onboarding_full_screen_adhan` | Full-screen adhan | পূর্ণ স্ক্রিন আযান |
| `onboarding_recommended_tap_to_allow` | Recommended – tap to allow | প্রস্তাবিত – অনুমতি দিতে ট্যাপ করুন |
| `onboarding_battery_unrestricted` | Battery: unrestricted | ব্যাটারি: সীমাহীন |
| `onboarding_tap_to_allow` | Tap to allow | অনুমতি দিতে ট্যাপ করুন |
| `onboarding_alarms_reminders` | Alarms & reminders | অ্যালার্ম ও রিমাইন্ডার |
| `onboarding_android_can_delay_alarms_to` | Android can delay alarms to save battery. These keep the adhan exactly on time. You can change them later in Settings → System. | ব্যাটারি বাঁচাতে অ্যান্ড্রয়েড অ্যালার্ম দেরি করাতে পারে। এগুলো আযানকে ঠিক সময়ে রাখে। পরে সেটিংস → সিস্টেম থেকে বদলাতে পারবেন। |
| `onboarding_adhan_on_time` | Adhan on time | সময়মতো আযান |
| `onboarding_allow_notifications` | Allow notifications | নোটিফিকেশনের অনুমতি দিন |
| `onboarding_notifications` | Notifications | নোটিফিকেশন |
| `onboarding_allow_notifications_so_the_app` | Allow notifications so the app can announce each prayer and play the adhan. | নোটিফিকেশনের অনুমতি দিন, যাতে অ্যাপ প্রতিটি নামাজের সময় জানাতে ও আযান বাজাতে পারে। |
| `onboarding_prayer_notifications` | Prayer notifications | নামাজের নোটিফিকেশন |
| `onboarding_you_can_also_enter_coordinates` | You can also enter coordinates in Settings → Location. | সেটিংস → অবস্থান-এ স্থানাঙ্কও দিতে পারেন। |
| `onboarding_or_pick_a_city` | Or pick a city | অথবা একটি শহর বেছে নিন |
| `onboarding_use_my_location` | Use my location | আমার অবস্থান ব্যবহার করুন |
| `onboarding_manual` | Manual | নিজে নির্ধারিত |
| `onboarding_automatic` | Automatic | স্বয়ংক্রিয় |
| `onboarding_current` | Current: %1$s | বর্তমান: %1$s |
| `onboarding_prayer_times_depend_on_where` | Prayer times depend on where you are. Using your location is most accurate; it stays on this phone. | নামাজের সময় আপনার অবস্থানের ওপর নির্ভর করে। আপনার অবস্থান ব্যবহার করা সবচেয়ে নির্ভুল; এটি এই ফোনেই থাকে। |
| `onboarding_your_location` | Your location | আপনার অবস্থান |
| `onboarding_let_s_set_it_up` | Let's set it up – it takes under a minute. | চলুন সেটআপ করি – এক মিনিটেরও কম লাগবে। |
| `onboarding_accurate_prayer_times_that_work` | Accurate prayer times that work offline, the adhan with your choice of sound, home-screen widgets, and a gentle prayer tracker. | ইন্টারনেট ছাড়াই নির্ভুল নামাজের সময়, আপনার পছন্দের শব্দে আযান, হোম স্ক্রিন উইজেট এবং একটি সহজ নামাজ ট্র্যাকার। |
| `onboarding_assalamu_alaikum` | Assalamu alaikum | আসসালামু আলাইকুম |
| `onboarding_permission_denied_pick_your_city` | Permission denied – pick your city below | অনুমতি দেওয়া হয়নি – নিচে আপনার শহর বেছে নিন |

## notification

| Key | English | বাংলা |
|---|---|---|
| `notification_min_s` | %1$s min %2$s s | %1$s মিনিট %2$s সেকেন্ড |
| `notification_the_adhan_is_played_by` | The adhan is played by a foreground service, so the full recording plays (up to the maximum time), not a short notification clip. Preview is limited to 30 seconds. | আযান একটি ফোরগ্রাউন্ড সার্ভিসের মাধ্যমে বাজে, তাই ছোট নোটিফিকেশন ক্লিপ নয়, পুরো রেকর্ডিং বাজে (সর্বোচ্চ সময় পর্যন্ত)। নমুনা ৩০ সেকেন্ডে সীমিত। |
| `notification_play_preview` |  Play preview |  নমুনা শুনুন |
| `notification_stop_preview` |  Stop preview |  নমুনা থামান |
| `notification_uses_media_volume` | Uses media volume | মিডিয়া ভলিউম ব্যবহার করে |
| `notification_plays_even_when_the_phone` | Plays even when the phone is on silent | ফোন সাইলেন্ট থাকলেও বাজে |
| `notification_use_alarm_volume` | Use alarm volume | অ্যালার্ম ভলিউম ব্যবহার করুন |
| `notification_loop_until_stopped_max_time` | Loop until stopped / max time | না থামানো পর্যন্ত / সর্বোচ্চ সময় পর্যন্ত বারবার বাজবে |
| `notification_maximum_play_time` | Maximum play time | সর্বোচ্চ বাজার সময় |
| `notification_playback` | Playback | প্লেব্যাক |
| `notification_mp3_ogg_m4a_wav_from` | MP3, OGG, M4A, WAV from your files | আপনার ফাইল থেকে MP3, OGG, M4A, WAV |
| `notification_custom_audio_file` | Custom audio file… | নিজস্ব অডিও ফাইল… |
| `notification_adhan_sound` | Adhan sound | আযানের শব্দ |
| `notification_pick_any_ringtone_alarm_or` | Pick any ringtone, alarm or notification sound | যেকোনো রিংটোন, অ্যালার্ম বা নোটিফিকেশনের শব্দ বেছে নিন |
| `notification_system_ringtone_alarm` | System ringtone / alarm… | সিস্টেম রিংটোন / অ্যালার্ম… |
| `notification_your_sounds` | Your sounds | আপনার শব্দ |
| `notification_built_in` | Built-in | অন্তর্নির্মিত |
| `notification_later` | Later | পরে |
| `notification_open_settings` | Open settings | সেটিংস খুলুন |
| `notification_android_14_requires_you_to` | Android 14+ requires you to allow "Full-screen notifications" for Prayer App so the adhan can show on the lock screen. On the next screen, turn on the switch for Prayer App, then come back. | লক স্ক্রিনে আযান দেখাতে অ্যান্ড্রয়েড ১৪+ এ Prayer App-এর জন্য "পূর্ণ স্ক্রিন নোটিফিকেশন" অনুমতি দিতে হয়। পরের স্ক্রিনে Prayer App-এর সুইচটি চালু করে ফিরে আসুন। |
| `notification_allow_full_screen_alarms` | Allow full-screen alarms | পূর্ণ স্ক্রিন অ্যালার্মের অনুমতি দিন |
| `notification_pre_prayer_reminder` | Pre-prayer reminder | নামাজের আগের রিমাইন্ডার |
| `notification_show_the_dua_after_the` | Show the dua after the adhan finishes | আযান শেষ হলে দোয়া দেখান |
| `notification_adhan_dua` | Adhan dua | আযানের দোয়া |
| `notification_vibrate` | Vibrate | কম্পন |
| `notification_lock_screen_alarm_with_stop` | Lock-screen alarm with Stop / Snooze | থামান / পরে বাজান বাটনসহ লক স্ক্রিন অ্যালার্ম |
| `notification_show_full_screen_notification` | Show full-screen notification | পূর্ণ স্ক্রিন নোটিফিকেশন দেখান |
| `notification_sound` | Sound | শব্দ |
| `notification_per_prayer` | Per prayer | প্রতি নামাজ |
| `notification_notifications_adhan` | Notifications & Adhan | নোটিফিকেশন ও আযান |

## start

| Key | English | বাংলা |
|---|---|---|
| `start_time_times_are_kept_in_order` | Times are kept in order (each prayer after the previous one, Isha before the next Fajr). | সময়গুলো ক্রমানুসারে রাখা হয় (প্রতিটি নামাজ আগেরটির পরে, এশা পরের ফজরের আগে)। |
| `start_time_isha_before_12_00_pm` | Isha before 12:00 PM counts as after midnight (the same night). | দুপুর ১২:০০-এর আগের এশা মধ্যরাতের পর (একই রাত) হিসেবে ধরা হয়। |
| `start_time_starts_at` | Starts at %1$s | শুরু %1$s-এ |
| `start_time_new_start_today` | New start today: %1$s | আজ নতুন শুরু: %1$s |
| `start_time_set_from_the_masjid_s` | Set from the masjid's clock time… | মসজিদের ঘড়ির সময় থেকে নির্ধারণ করুন… |
| `start_time_allowed_360_to_360_min` | Allowed: −360 to +360 min (6 hours either way). | অনুমোদিত: −৩৬০ থেকে +৩৬০ মিনিট (দুই দিকে ৬ ঘণ্টা)। |
| `start_time_fixed_clock_time_every_day` | Fixed clock time every day | প্রতিদিন নির্দিষ্ট ঘড়ির সময় |
| `start_time_calculated_time_offset` | Calculated time + offset | হিসাবকৃত সময় + সমন্বয় |
| `start_time_calculated_today` | Calculated today: %1$s | আজ হিসাবকৃত: %1$s |
| `start_time_start_time` | %1$s start time | %1$s শুরুর সময় |
| `start_time_these_change_when_each_prayer` | These change when each prayer STARTS. The adhan alarm, notifications, widgets, Today and tracking all use the adjusted time. To keep the real start time and add the masjid's congregation time instead, use Settings › Iqamah. | এগুলো প্রতিটি নামাজের ওয়াক্ত শুরুর সময় বদলায়। আযান অ্যালার্ম, নোটিফিকেশন, উইজেট, আজ ও ট্র্যাকিং সবই সমন্বিত সময় ব্যবহার করে। আসল শুরুর সময় রেখে মসজিদের জামাতের সময় যোগ করতে চাইলে সেটিংস › ইকামত ব্যবহার করুন। |
| `start_time_prayer_start_time_adhan` | Prayer start time (adhan) | নামাজ শুরুর সময় (আযান) |
| `start_time_limited_to_keep_prayer_order` | %1$s · limited to keep prayer order | %1$s · নামাজের ক্রম রাখতে সীমিত |
| `start_time_calculated` | Calculated %1$s | হিসাবকৃত %1$s |
| `start_time_calculated_2` | Calculated %1$s %2$s → %3$s | হিসাবকৃত %1$s %2$s → %3$s |
| `start_time_fixed_calculated` | Fixed %1$s · calculated %2$s | নির্দিষ্ট %1$s · হিসাবকৃত %2$s |
| `start_time_min_h_min` | %1$s%2$s min (%3$s h %4$s min) | %1$s%2$s মিনিট (%3$s ঘণ্টা %4$s মিনিট) |
| `start_time_min` | %1$s%2$s min | %1$s%2$s মিনিট |
| `start_time_0_min` | 0 min | ০ মিনিট |

## system

| Key | English | বাংলা |
|---|---|---|
| `system_xiaomi_redmi_poco_settings_apps` | • Xiaomi / Redmi / POCO: Settings › Apps › Prayer App › Autostart ON, Battery saver: No restrictions.<br>• Samsung: Settings › Battery › Background usage limits – add Prayer App to "Never sleeping apps".<br>• Huawei / Honor: Battery › App launch › Prayer App › Manage manually (all on).<br>• OnePlus / Oppo / Realme / Vivo: Battery › allow background activity and auto-launch.<br>• Keep Prayer App out of any "cleaner" or task-killer apps. | • Xiaomi / Redmi / POCO: সেটিংস › অ্যাপস › Prayer App › অটোস্টার্ট চালু, ব্যাটারি সেভার: কোনো সীমাবদ্ধতা নেই।<br>• Samsung: সেটিংস › ব্যাটারি › ব্যাকগ্রাউন্ড ব্যবহারের সীমা – Prayer App-কে "কখনো ঘুমাবে না এমন অ্যাপ"-এ যোগ করুন।<br>• Huawei / Honor: ব্যাটারি › অ্যাপ লঞ্চ › Prayer App › নিজে পরিচালনা করুন (সব চালু)।<br>• OnePlus / Oppo / Realme / Vivo: ব্যাটারি › ব্যাকগ্রাউন্ড কার্যক্রম ও অটো-লঞ্চের অনুমতি দিন।<br>• যেকোনো "ক্লিনার" বা টাস্ক-কিলার অ্যাপ থেকে Prayer App দূরে রাখুন। |
| `system_phone_maker_tips` | Phone maker tips | ফোন নির্মাতা অনুযায়ী পরামর্শ |
| `system_needed_for_automatic_location` | Needed for automatic location | স্বয়ংক্রিয় অবস্থানের জন্য দরকার |
| `system_manual_city_in_use` | Manual city in use | নিজে নির্ধারিত শহর ব্যবহৃত হচ্ছে |
| `system_needed_for_the_lock_screen` | Needed for the lock-screen alarm | লক স্ক্রিন অ্যালার্মের জন্য দরকার |
| `system_not_needed_setting_off` | Not needed (setting off) | দরকার নেই (সেটিং বন্ধ) |
| `system_full_screen_notifications` | Full-screen notifications | পূর্ণ স্ক্রিন নোটিফিকেশন |
| `system_restricted_may_delay_or_kill` | Restricted – may delay or kill the adhan | সীমিত – আযান দেরি বা বন্ধ হতে পারে |
| `system_unrestricted` | Unrestricted | সীমাহীন |
| `system_battery_optimisation` | Battery optimisation | ব্যাটারি অপটিমাইজেশন |
| `system_not_allowed_adhan_may_be` | Not allowed – adhan may be late | অনুমতি নেই – আযান দেরিতে হতে পারে |
| `system_allowed_adhan_is_on_time` | Allowed – adhan is on time | অনুমতি আছে – আযান সময়মতো হবে |
| `system_alarms_reminders_exact_alarms` | Alarms & reminders (exact alarms) | অ্যালার্ম ও রিমাইন্ডার (নির্দিষ্ট অ্যালার্ম) |
| `system_turned_off_tap_to_enable` | Turned off – tap to enable | বন্ধ আছে – চালু করতে ট্যাপ করুন |
| `system_enabled` | Enabled | চালু |
| `system_adhan_notification_channel` | Adhan notification channel | আযান নোটিফিকেশন চ্যানেল |
| `system_blocked_tap_to_allow` | Blocked – tap to allow | বন্ধ করা আছে – অনুমতি দিতে ট্যাপ করুন |
| `system_these_system_settings_can_stop` | These system settings can stop the adhan from playing on time. Anything red needs your attention. | এই সিস্টেম সেটিংসগুলো সময়মতো আযান বাজতে বাধা দিতে পারে। লাল চিহ্নিত বিষয়গুলোতে আপনার মনোযোগ দরকার। |

## times

| Key | English | বাংলা |
|---|---|---|
| `times_upcoming_islamic_holidays` | Upcoming Islamic holidays | আসন্ন ইসলামি দিবস |
| `times_tap_a_prayer_to_cycle` | Tap a prayer to cycle its alert: off → silent → beep → adhan | সতর্কতা বদলাতে নামাজে ট্যাপ করুন: বন্ধ → নীরব → বিপ → আযান |
| `times_last_third` | Last Third | রাতের শেষ তৃতীয়াংশ |
| `times_next_day` | Next day | পরের দিন |
| `times_previous_day` | Previous day | আগের দিন |
| `times_could_not_calculate_the_timetable` | Could not calculate the timetable | সময়সূচি হিসাব করা যায়নি |

## today

| Key | English | বাংলা |
|---|---|---|
| `today_update_ui_your_download_is_verified_on` | Your download is verified. On the next Android screen, enable ‘Allow from this source’, then press Back. The installer will continue automatically. If you decline, your file stays ready for later. | আপনার ডাউনলোড যাচাই হয়েছে। পরের অ্যান্ড্রয়েড স্ক্রিনে ‘এই উৎস থেকে অনুমতি দিন’ চালু করে ফিরে আসুন। ইনস্টলার নিজে থেকেই চলবে। অনুমতি না দিলে ফাইলটি পরের জন্য প্রস্তুত থাকবে। |
| `today_update_ui_allow_installing_updates` | Allow installing updates | আপডেট ইনস্টলের অনুমতি দিন |
| `today_update_ui_enable_update_notifications` | Enable update notifications | আপডেট নোটিফিকেশন চালু করুন |
| `today_update_ui_accept_to_download_in_the` | Accept to download in the background, then install securely. | সম্মতি দিলে ব্যাকগ্রাউন্ডে ডাউনলোড হয়ে নিরাপদে ইনস্টল হবে। |
| `today_update_ui_verified_download_ready_to_insta` | Verified download ready to install | যাচাইকৃত ডাউনলোড ইনস্টলের জন্য প্রস্তুত |
| `today_update_ui_confirm_the_update_in_android` | Confirm the update in Android's installer | অ্যান্ড্রয়েডের ইনস্টলারে আপডেট নিশ্চিত করুন |
| `today_update_ui_downloading_you_can_leave_the` | Downloading %1$s%% · you can leave the app | ডাউনলোড হচ্ছে %1$s%% · আপনি অ্যাপ ছেড়ে যেতে পারেন |
| `today_update_ui_update_available` | Update available · %1$s | আপডেট পাওয়া যাচ্ছে · %1$s |

## other

| Key | English | বাংলা |
|---|---|---|
| `app_name` | Prayer App | Prayer App |
| `action_done` | Done | সম্পন্ন |
| `action_retry` | Retry | আবার চেষ্টা করুন |
| `action_ok` | OK | ঠিক আছে |
| `days` (one) | %1$d day | %1$d দিন |
| `days` (other) | %1$d days | %1$d দিন |
| `days_of` | %1$s/%2$s days | %1$s/%2$s দিন |
| `tab_history` | History | ইতিহাস |
| `tab_qada` | Qada | কাযা |
| `tab_nafl` | Nafl | নফল |
| `home_history` | Your history | আপনার ইতিহাস |
| `home_history_sub` | Day, week, month and year in Streaks | ধারাবাহিকতায় দিন, সপ্তাহ, মাস ও বছর |
| `range_day` | Day | দিন |
| `range_week` | Week | সপ্তাহ |
| `range_month` | Month | মাস |
| `range_year` | Year | বছর |
| `unit_rk` | rk | রাকাত |
| `unit_pg` | pg | পৃ. |
| `unit_days` | days | দিন |
| `unit_counts` | counts | বার |
| `unit_pages` | pages | পৃষ্ঠা |
| `hint_tap_prayer` | tap a prayer | নামাজে ট্যাপ করুন |
| `hint_optional` | optional | ঐচ্ছিক |
| `counters` (one) | %1$d counter | %1$dটি কাউন্টার |
| `counters` (other) | %1$d counters | %1$dটি কাউন্টার |
| `counters_note` | Custom and hidden counters with history are listed too. | ইতিহাস আছে এমন নিজস্ব ও লুকানো কাউন্টারও দেখানো হয়। |
| `health_attention` | needs attention | মনোযোগ দরকার |
| `fard_breakdown` | %1$s on time · %2$s late · %3$s missed | %1$s সময়মতো · %2$s দেরিতে · %3$s ছুটেছে |
| `fard_tap_hint` | Tap a prayer to mark or change it. | চিহ্নিত বা পরিবর্তন করতে নামাজে ট্যাপ করুন। |
| `fard_empty` | No prayers tracked in this period yet. | এই সময়কালে এখনো কোনো নামাজ ট্র্যাক করা হয়নি। |
| `fard_run` | Longest run with all 5: %1$s | টানা সবচেয়ে বেশি পাঁচ ওয়াক্ত: %1$s |
| `best_day` | Best day: %1$s · %2$d fard | সেরা দিন: %1$s · %2$d ফরজ |
| `open_day` | Open day | দিনটি খুলুন |
| `sunnah_of_daily` | of 12/day | দৈনিক ১২-এর মধ্যে |
| `rakaat_n` | %1$s rakaat | %1$s রাকাত |
| `rakaat` (one) | %1$d rakaat | %1$d রাকাত |
| `rakaat` (other) | %1$d rakaat | %1$d রাকাত |
| `log_nafl` | Log nafl | নফল যোগ করুন |
| `log_qada` | Log qada | কাযা যোগ করুন |
| `target_n` | target %1$s | লক্ষ্য %1$s |
| `no_target` | no target | লক্ষ্য নেই |
| `avg_day` | avg %1$s a day | দৈনিক গড়ে %1$s |
| `hidden_item` | %1$s (hidden) | %1$s (লুকানো) |
| `show_more` | Show %1$d more | আরও %1$dটি দেখুন |
| `show_less` | Show less | কম দেখুন |
| `chart_value` | %1$s: %2$s | %1$s: %2$s |
| `chart_none` | %1$s: no data | %1$s: তথ্য নেই |
| `chart_desc` | Chart: %1$s | চার্ট: %1$s |
| `language_title` | Language | ভাষা |
| `language_system` | System default | সিস্টেমের ভাষা |
| `language_english` | English | English |
| `language_bangla` | বাংলা | বাংলা |
| `language_section` | Language | ভাষা |
| `mode_off` | Off | বন্ধ |
| `mode_silent_notification` | Silent notification | নীরব নোটিফিকেশন |
| `mode_beep` | Beep | বিপ |
| `mode_adhan_sound` | Adhan / sound | আযান / শব্দ |
| `asr_standard_shafi_i_maliki_hanbali` | Standard (Shafi'i, Maliki, Hanbali) | সাধারণ (শাফেয়ি, মালেকি, হাম্বলি) |
| `asr_hanafi` | Hanafi | হানাফি |
| `highlat_none` | None | কোনোটি নয় |
| `highlat_middle_of_the_night` | Middle of the night | রাতের মধ্যভাগ |
| `highlat_one_seventh_of_the_night` | One seventh of the night | রাতের এক-সপ্তমাংশ |
| `highlat_twilight_angle` | Twilight angle | গোধূলির কোণ |
| `nav_prayers` | Prayers | নামাজ |
| `nav_times` | Times | সময়সূচি |
| `nav_settings` | Settings | সেটিংস |
| `years` (one) | %1$d year | %1$d বছর |
| `years` (other) | %1$d years | %1$d বছর |
| `months` (one) | %1$d month | %1$d মাস |
| `months` (other) | %1$d months | %1$d মাস |
| `time_am` | am | পূর্বাহ্ণ |
| `time_pm` | pm | অপরাহ্ণ |
| `time_am_upper` | AM | পূর্বাহ্ণ |
| `time_pm_upper` | PM | অপরাহ্ণ |
| `countdown_hm` | %1$sh %2$sm | %1$s ঘ. %2$s মি. |
| `countdown_m` | %1$sm | %1$s মি. |
| `weekday_mon_letter` | M | সো |
| `weekday_wed_letter` | W | বু |
| `weekday_fri_letter` | F | শু |
| `grid_cell` | %1$s: %2$s | %1$s: %2$s |
| `grid_value` | %1$s of %2$s %3$s | %2$s-এর মধ্যে %1$s %3$s |
| `grid_no_data` | no data | তথ্য নেই |
| `grid_unit_prayed` | prayed | আদায় |
| `dua_short` | Allahumma Rabba hadhihi-d-da'wati-t-tammah… | আল্লাহুম্মা রব্বা হাযিহিদ দাওয়াতিত তাম্মাহ… |
| `dua_full` | Allahumma Rabba hadhihi-d-da'wati-t-tammah, wa-s-salati-l-qa'imah, ati Muhammadan al-wasilata wa-l-fadilah, wa-b'athhu maqaman mahmudan alladhi wa'adtah.<br><br>O Allah, Lord of this perfect call and established prayer, grant Muhammad the intercession and favour, and raise him to the praised station You promised him. | আল্লাহুম্মা রব্বা হাযিহিদ দাওয়াতিত তাম্মাহ, ওয়াস সালাতিল কায়িমাহ, আতি মুহাম্মাদানিল ওয়াসিলাতা ওয়াল ফাদিলাহ, ওয়াবআসহু মাকামাম মাহমুদানিল্লাযি ওয়াআদতাহ।<br><br>হে আল্লাহ, এই পরিপূর্ণ আহ্বান ও প্রতিষ্ঠিত নামাজের রব, মুহাম্মাদ (সা.)-কে ওসিলা ও মর্যাদা দান করুন এবং তাঁকে সেই প্রশংসিত স্থানে পৌঁছে দিন যার প্রতিশ্রুতি আপনি তাঁকে দিয়েছেন। |
| `midnight` | Midnight | মধ্যরাত |
| `midnight_abbr` | MID | মধ্য. |
| `error_generic` | Something went wrong (%1$s). Details are in Settings > App > Diagnostics. | কিছু একটা সমস্যা হয়েছে (%1$s)। বিস্তারিত সেটিংস > অ্যাপ > ডায়াগনস্টিকস-এ আছে। |
| `holidays_note_adjusted` | Dates use the Umm al-Qura calendar adjusted by %1$s day(s); local moon sighting may differ by a day. | তারিখগুলো উম্মুল কুরা ক্যালেন্ডার অনুযায়ী, %1$s দিন সমন্বয়সহ; স্থানীয় চাঁদ দেখার কারণে এক দিন পার্থক্য হতে পারে। |
| `holidays_note` | Dates use the Umm al-Qura calendar; local moon sighting may differ by a day. | তারিখগুলো উম্মুল কুরা ক্যালেন্ডার অনুযায়ী; স্থানীয় চাঁদ দেখার কারণে এক দিন পার্থক্য হতে পারে। |
| `local_backup_worker_backup_failed` | Backup failed | ব্যাকআপ ব্যর্থ হয়েছে |
| `preference_json_unsupported_preference_type` | Unsupported preference type | অসমর্থিত সেটিংসের ধরন |
| `preference_json_too_many_preferences` | Too many preferences | অতিরিক্ত সেটিংস |
| `preference_json_unsupported_preference` | Unsupported preference | অসমর্থিত সেটিং |
| `worship_summary_choose_a_day_week_month` | Choose a day, week, month or year | দিন, সপ্তাহ, মাস বা বছর বেছে নিন |
| `components_increase` | Increase %1$s | %1$s বাড়ান |
| `components_decrease` | Decrease %1$s | %1$s কমান |
| `prayers_iqama_in` | Iqama in %1$s | ইকামত বাকি %1$s |
| `prayers_at` | %1$s %2$s %3$s at %4$s | %1$s %2$s %3$s, %4$s-এ |
| `prayers_left_until` | left until | বাকি আছে |
| `prayers_since` | since %1$s | %1$s-এর পর থেকে |
| `prayers_could_not_calculate_prayer_times` | Could not calculate prayer times | নামাজের সময় হিসাব করা যায়নি |
| `charts_5_prayed` | 5 prayed | ৫ আদায় |
| `charts_no_data` | No data | তথ্য নেই |
| `charts_rate_chart` | Rate chart | হারের চার্ট |
| `calendar_in_d` | in %1$s d | %1$s দিন পর |
| `calendar_islamic_holidays` | Islamic Holidays | ইসলামি দিবস |
| `calendar_next_month` | Next month | পরের মাস |
| `calendar_previous_month` | Previous month | আগের মাস |
| `calendar_monthly_calendar` | Monthly Calendar | মাসিক ক্যালেন্ডার |
| `install_receiver_installer_confirmation_was_miss` | Installer confirmation was missing | ইনস্টলারের নিশ্চিতকরণ পাওয়া যায়নি |
| `install_receiver_update` | Update | আপডেট |
| `install_receiver_tap_update_to_finish_in` | Tap Update to finish in Android's installer | অ্যান্ড্রয়েডের ইনস্টলারে শেষ করতে আপডেট চাপুন |
| `install_receiver_confirm_prayer_app_update` | Confirm prayer app update | Prayer App আপডেট নিশ্চিত করুন |
| `widgets_could_not_load_widget_open` | Could not load widget. Open the app to retry. | উইজেট লোড করা যায়নি। আবার চেষ্টা করতে অ্যাপ খুলুন। |
| `off_lower` | off | বন্ধ |

## beta.16 Qibla additions

| Key | English | বাংলা |
|---|---|---|
| `qibla_unreliable` | Compass not reliable | কম্পাস নির্ভরযোগ্য নয় |
| `qibla_unreliable_hint` | The direction shown may be wrong. Fix the compass before you use it to pray. | দেখানো দিকটি ভুল হতে পারে। নামাজের জন্য ব্যবহারের আগে কম্পাস ঠিক করে নিন। |
| `qibla_fix_now` | Fix compass | কম্পাস ঠিক করুন |
| `qibla_cal3` | On a foldable phone, calibrate again after folding or unfolding it. | ফোল্ড ফোনে ভাঁজ বা খোলার পর আবার ক্যালিব্রেট করুন। |
| `qibla_diag_title` | Compass diagnostics | কম্পাস ডায়াগনস্টিকস |
| `qibla_diag_note` | Azimuths are measured from magnetic north. The shown heading adds declination. | অ্যাজিমুথ চৌম্বকীয় উত্তর থেকে মাপা। দেখানো দিকে চৌম্বক বিচ্যুতি যোগ করা হয়। |
| `qibla_diag_sensor` | Sensor | সেন্সর |
| `qibla_diag_source` | Source | উৎস |
| `qibla_diag_magnetic` | Magnetic azimuth (accel + magnetometer) | চৌম্বক অ্যাজিমুথ (অ্যাক্সিলোমিটার + ম্যাগনেটোমিটার) |
| `qibla_diag_rv` | Rotation vector azimuth | রোটেশন ভেক্টর অ্যাজিমুথ |
| `qibla_diag_drift` | Difference between them | দুটির পার্থক্য |
| `qibla_diag_shown` | Shown heading (true north) | দেখানো দিক (প্রকৃত উত্তর) |
| `qibla_diag_decl` | Declination | চৌম্বক বিচ্যুতি |
| `qibla_diag_field` | Field strength | চৌম্বক ক্ষেত্রের মান |
| `qibla_diag_mag_acc` | Magnetometer accuracy | ম্যাগনেটোমিটারের নির্ভুলতা |
| `qibla_diag_rv_acc` | Rotation vector accuracy | রোটেশন ভেক্টরের নির্ভুলতা |
| `qibla_diag_err` | Estimated heading error | আনুমানিক দিকের ত্রুটি |
| `qibla_diag_pitch` | Pitch | সামনে-পেছনে হেলানো |
| `qibla_diag_roll` | Roll | ডানে-বামে হেলানো |
| `qibla_diag_rotation` | Display rotation | ডিসপ্লের ঘূর্ণন |
| `qibla_diag_screen` | Screen | স্ক্রিন |
| `qibla_diag_fold` | Fold posture | ফোল্ডের অবস্থা |
| `qibla_diag_status` | Status | অবস্থা |
| `qibla_diag_none` | — | — |
| `qibla_diag_deg` | %1$s° | %1$s° |
| `qibla_diag_ut` | %1$s µT | %1$s µT |
| `qibla_diag_screen_value` | %1$s × %2$s dp · #%3$s | %1$s × %2$s dp · #%3$s |
| `qibla_diag_sensor_value` | %1$s · type %2$s | %1$s · ধরন %2$s |
| `qibla_acc_unreliable` | Unreliable | নির্ভরযোগ্য নয় |
| `qibla_acc_low` | Low | কম |
| `qibla_acc_medium` | Medium | মাঝারি |
| `qibla_acc_high` | High | ভালো |
| `qibla_fold_closed` | Folded | ভাঁজ করা |
| `qibla_fold_half` | Half open | আধখোলা |
| `qibla_fold_open` | Unfolded | খোলা |
| `qibla_fold_unknown` | Not reported | জানা যায়নি |
| `qibla_fold_value` | %1$s (%2$s°) | %1$s (%2$s°) |
| `qibla_diag_copy` | Copy | কপি করুন |
