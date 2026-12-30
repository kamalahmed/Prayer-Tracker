# Bangla fixes in beta.17

## Root cause of the "cut-off" translations

The translations were not cut off in the app. Every underlined entry is complete in `app/src/main/res/values-bn/strings.xml` and in the previous `docs/BANGLA_STRINGS_REVIEW.md`, for example "শুরুর সময়", "আযান + ইকামত" and "পরবর্তী নামাজ ও চলমান কাউন্টডাউন".

The review file used a wide three-column table. On the phone it was scrolled sideways, and the Bangla column was clipped at the right edge of the viewer, so the last word of many entries was hidden. No generation, escaping, nukta or zero-width-character bug was found.

The review file now uses a stacked list that wraps on narrow screens. All entries were also checked by a script (trailing connectors, possessive endings, length and word-count ratios) and read through by hand. `BanglaTruncationTest` now fails if a Bangla string ends in `+`, `ও` or another connector, a possessive `-র`/`-ের`, or is far shorter than its English source.

## Other changes

- AM / PM is এএম / পিএম in screens, widgets, notifications, the last-update time and the clock pickers.
- The home page prayer circles always show the full Bangla name, such as মাগরিব.
- Elsewhere in Bangla (calendar header, calculation preview, Times, widgets) the full name is measured against the available width and shortened only when it does not fit. English labels are unchanged.
- Letter spacing is off for Bangla headings so joined letters stay together.

## Changed strings (63)

- EN: am  
  Before: পূর্বাহ্ণ  
  After: এএম  
  `time_am`
- EN: pm  
  Before: অপরাহ্ণ  
  After: পিএম  
  `time_pm`
- EN: AM  
  Before: পূর্বাহ্ণ  
  After: এএম  
  `time_am_upper`
- EN: PM  
  Before: অপরাহ্ণ  
  After: পিএম  
  `time_pm_upper`
- EN: Fixed clock time · AM / PM  
  Before: নির্দিষ্ট সময় · পূর্বাহ্ণ / অপরাহ্ণ  
  After: নির্দিষ্ট সময় · এএম / পিএম  
  `iqamah_fixed_clock_time_am_pm`
- EN: Tap to set · AM / PM  
  Before: নির্ধারণ করতে ট্যাপ করুন · পূর্বাহ্ণ / অপরাহ্ণ  
  After: নির্ধারণ করতে ট্যাপ করুন · এএম / পিএম  
  `iqamah_tap_to_set_am_pm`
- EN: am / pm  
  Before: পূর্বাহ্ণ / অপরাহ্ণ  
  After: এএম / পিএম  
  `widget_config_am_pm`
- EN: Isha before 12:00 PM counts as after midnight (the same night).  
  Before: দুপুর ১২:০০-এর আগের এশা মধ্যরাতের পর (একই রাত) হিসেবে ধরা হয়।  
  After: ১২:০০ পিএম-এর আগের এশা মধ্যরাতের পর (একই রাত) হিসেবে ধরা হয়।  
  `start_time_isha_before_12_00_pm`
- EN: All five prayers in a row with the hijri day  
  Before: এক সারিতে পাঁচ ওয়াক্ত নামাজ ও হিজরি দিন  
  After: এক সারিতে পাঁচ ওয়াক্ত নামাজ ও হিজরি তারিখ  
  `widget_desc_wide`
- EN: 4×1 · all five prayers in a row with the hijri day  
  Before: ৪×১ · এক সারিতে পাঁচ ওয়াক্ত নামাজ ও হিজরি দিন  
  After: ৪×১ · এক সারিতে পাঁচ ওয়াক্ত নামাজ ও হিজরি তারিখ  
  `widget_kind_desc_all_wide`
- EN: 24-hour, hijri, abbreviations, count-up  
  Before: ২৪ ঘণ্টা, হিজরি, সংক্ষিপ্ত নাম, অতিবাহিত সময়  
  After: ২৪ ঘণ্টা, হিজরি তারিখ, সংক্ষিপ্ত নাম, অতিবাহিত সময়  
  `settings_24_hour_hijri_abbreviations_count`
- EN: Light  
  Before: হালকা  
  After: লাইট  
  `widget_light`
- EN: Minimal  
  Before: সাধারণ  
  After: মিনিমাল  
  `widget_minimal`
- EN: Just the next prayer, as text  
  Before: শুধু পরবর্তী নামাজ, লেখা হিসেবে  
  After: শুধু পরবর্তী নামাজ, লেখা আকারে  
  `widget_desc_minimal`
- EN: Next + streak  
  Before: পরবর্তী + ধারা  
  After: পরবর্তী নামাজ + ধারাবাহিকতা  
  `widget_kind_next_streak`
- EN: Streak tracker  
  Before: ধারা ট্র্যাকার  
  After: ধারাবাহিকতা ট্র্যাকার  
  `widget_kind_streak_tracker`
- EN: Minimal text  
  Before: শুধু লেখা  
  After: মিনিমাল লেখা  
  `widget_kind_minimal_text`
- EN: FJR, DHR, ASR, MGB, ISH  
  Before: ফজর, যোহর, আসর, মাগ., এশা  
  After: জায়গা কম হলে ছোট নাম দেখাবে, যেমন মাগরিব → মাগ.  
  `prayer_settings_fjr_dhr_asr_mgb_ish`
- EN: How to find the Qibla  
  Before: কিভাবে কিবলা খুঁজবেন  
  After: কীভাবে কিবলা খুঁজবেন  
  `qibla_help`
- EN: Move the phone in a figure-8 a few times.  
  Before: ফোনটি কয়েকবার ইংরেজি ৮-এর মতো করে ঘোরান।  
  After: ফোনটি কয়েকবার ইংরেজি 8-এর মতো করে ঘোরান।  
  `qibla_cal1`
- EN: Streak  
  Before: ধারা  
  After: ধারাবাহিকতা  
  `kpi_streak`
- EN: Current streak  
  Before: বর্তমান ধারা  
  After: বর্তমান ধারাবাহিকতা  
  `streak_current`
- EN: Best streak  
  Before: সেরা ধারা  
  After: সেরা ধারাবাহিকতা  
  `streak_best`
- EN: Current streak: %1$s  
  Before: বর্তমান ধারা: %1$s  
  After: বর্তমান ধারাবাহিকতা: %1$s  
  `drill_streak`
- EN: Longest run with all 5: %1$s  
  Before: টানা সবচেয়ে বেশি পাঁচ ওয়াক্ত: %1$s  
  After: টানা সবচেয়ে বেশি দিন পাঁচ ওয়াক্ত: %1$s  
  `fard_run`
- EN: Set %1$s alarm  
  Before: %1$s অ্যালার্ম দিন  
  After: %1$s নামাজের অ্যালার্ম দিন  
  `drill_alarm`
- EN: Set %1$s alarm  
  Before: %1$s অ্যালার্ম দিন  
  After: %1$s নামাজের অ্যালার্ম দিন  
  `tip_ontime_action`
- EN: Less  
  Before: কম  
  After: কম দেখুন  
  `coach_less`
- EN: You're steady at %1$s, so read one page right after it.  
  Before: %1$s-এ আপনি নিয়মিত, তাই এর ঠিক পরেই এক পৃষ্ঠা পড়ুন।  
  After: %1$s নামাজে আপনি নিয়মিত, তাই এর ঠিক পরেই এক পৃষ্ঠা পড়ুন।  
  `tip_quran_anchor`
- EN: Return to %1$s  
  Before: %1$s-এ ফিরে আসুন  
  After: আবার %1$s শুরু করুন  
  `tip_sunnah_title`
- EN: Even 33 SubhanAllah after one prayer keeps the habit alive.  
  Before: এক ওয়াক্ত নামাজের পর ৩৩ বার সুবহানাল্লাহও অভ্যাসটি বাঁচিয়ে রাখে।  
  After: এক ওয়াক্ত নামাজের পর মাত্র ৩৩ বার সুবহানাল্লাহ পড়লেও অভ্যাসটি টিকে থাকে।  
  `tip_dhikr_body`
- EN: %1$s prayers made up of %2$s  
  Before: %2$s-এর মধ্যে %1$sটি নামাজ আদায়  
  After: %2$s-এর মধ্যে %1$sটি নামাজ আদায় হয়েছে  
  `qada_made_up_of`
- EN: It's time for %1$s  
  Before: এখন %1$s  
  After: %1$s — সময় হয়েছে  
  `alarm_receiver_it_s_time_for`
- EN: %1$s at %2$s  
  Before: %1$s %2$s-এ  
  After: %1$s শুরু হবে %2$s-এ  
  `alarm_receiver_at`
- EN: Iqamah – %1$s now  
  Before: ইকামত – %1$s এখন  
  After: ইকামত – এখন %1$s  
  `alarm_receiver_iqamah_now`
- EN: Shown while the before-iqamah alarm plays, and used as a loud fallback.  
  Before: ইকামতের আগের অ্যালার্ম বাজার সময় দেখানো হয় এবং বিকল্প উচ্চ সতর্কতা হিসেবে ব্যবহৃত হয়।  
  After: ইকামতের আগের অ্যালার্ম বাজার সময় দেখানো হয় এবং বিকল্প জোরালো সতর্কতা হিসেবে ব্যবহৃত হয়।  
  `notifications_shown_while_the_before_iqamah`
- EN: Out of range %1$s.%2$s  
  Before: সীমার বাইরে %1$s.%2$s  
  After: %1$s.%2$s সীমার বাইরে  
  `backup_codec_out_of_range`
- EN: Invalid %1$s.%2$s  
  Before: অবৈধ %1$s.%2$s  
  After: %1$s.%2$s অবৈধ  
  `backup_codec_invalid`
- EN: Could not load your Nafl tracker. Tap Retry; your saved history has not been deleted.  
  Before: আপনার নফল ট্র্যাকার লোড করা যায়নি। আবার চেষ্টা করুন চাপুন; আপনার সংরক্ষিত ইতিহাস মুছে যায়নি।  
  After: আপনার নফল ট্র্যাকার লোড করা যায়নি। “আবার চেষ্টা করুন” চাপুন; আপনার সংরক্ষিত ইতিহাস মুছে যায়নি।  
  `nafl_could_not_load_your_nafl`
- EN: Check off a deed. Count opens today’s tasbih; Edit can backfill counts. Quran pages and minutes are optional.  
  Before: আমল চিহ্নিত করুন। গুনুন চাপলে আজকের তাসবিহ খুলবে; সম্পাদনা দিয়ে আগের গণনা যোগ করা যায়। কুরআনের পৃষ্ঠা ও মিনিট ঐচ্ছিক।  
  After: আমল চিহ্নিত করুন। “গুনুন” চাপলে আজকের তাসবিহ খুলবে; “সম্পাদনা” দিয়ে আগের গণনা যোগ করা যায়। কুরআনের পৃষ্ঠা ও মিনিট ঐচ্ছিক।  
  `nafl_check_off_a_deed_count`
- EN: Each lap = %1$s. Your daily total keeps growing after the target.  
  Before: প্রতি চক্র = %1$s। লক্ষ্যের পরও দিনের মোট বাড়তে থাকে।  
  After: প্রতি চক্র = %1$s। লক্ষ্য পূরণের পরও দিনের মোট বাড়তে থাকে।  
  `tasbih_activity_each_lap_your_daily_total`
- EN: Battery: unrestricted  
  Before: ব্যাটারি: সীমাহীন  
  After: ব্যাটারি: কোনো সীমাবদ্ধতা নেই  
  `onboarding_battery_unrestricted`
- EN: Unrestricted  
  Before: সীমাহীন  
  After: কোনো সীমাবদ্ধতা নেই  
  `system_unrestricted`
- EN: Android can delay alarms to save battery. These keep the adhan exactly on time. You can change them later in Settings → System.  
  Before: ব্যাটারি বাঁচাতে অ্যান্ড্রয়েড অ্যালার্ম দেরি করাতে পারে। এগুলো আযানকে ঠিক সময়ে রাখে। পরে সেটিংস → সিস্টেম থেকে বদলাতে পারবেন।  
  After: ব্যাটারি বাঁচাতে অ্যান্ড্রয়েড অ্যালার্ম দেরি করাতে পারে। এগুলো চালু থাকলে আযান ঠিক সময়ে বাজে। পরে সেটিংস → সিস্টেম থেকে বদলাতে পারবেন।  
  `onboarding_android_can_delay_alarms_to`
- EN: Iqama in %1$s  
  Before: ইকামত বাকি %1$s  
  After: ইকামতের বাকি %1$s  
  `prayers_iqama_in`
- EN: To (YYYY-MM-DD)  
  Before: পর্যন্ত (YYYY-MM-DD)  
  After: শেষ তারিখ (YYYY-MM-DD)  
  `qada_to_yyyy_mm_dd`
- EN: From (YYYY-MM-DD)  
  Before: থেকে (YYYY-MM-DD)  
  After: শুরুর তারিখ (YYYY-MM-DD)  
  `qada_from_yyyy_mm_dd`
- EN: Shared with the Tasbih counter's tap haptics  
  Before: তাসবিহ কাউন্টারের ট্যাপ কম্পনের সাথে একই  
  After: তাসবিহ কাউন্টারের ট্যাপ কম্পনের সাথে যুক্ত  
  `qada_shared_with_the_tasbih_counter`
- EN: One fewer %1$s  
  Before: একটি কম %1$s  
  After: %1$s একটি কমান  
  `qada_one_fewer`
- EN: EARLIER · FOLDED BY WEEK AND MONTH  
  Before: আগের · সপ্তাহ ও মাস অনুযায়ী গোটানো  
  After: আগের হিসাব · সপ্তাহ ও মাস অনুযায়ী গোটানো  
  `qada_earlier_folded_by_week_and`
- EN: Stop after  
  Before: যতক্ষণ পর থামবে  
  After: থামার সময়সীমা  
  `iqamah_stop_after`
- EN: Custom minutes before  
  Before: নিজের মতো কত মিনিট আগে  
  After: নিজের মতো মিনিট দিন  
  `iqamah_custom_minutes_before`
- EN: At iqamah  
  Before: ইকামতের সময়  
  After: ইকামতের ঠিক সময়ে  
  `iqamah_at_iqamah`
- EN: Display on Times / Today; does not enable alarms  
  Before: সময়সূচি / আজ-এ দেখায়; অ্যালার্ম চালু করে না  
  After: সময়সূচি ও নামাজ পাতায় দেখায়; অ্যালার্ম চালু করে না  
  `iqamah_display_on_times_today_does`
- EN: Maximum play time  
  Before: সর্বোচ্চ বাজার সময়  
  After: বাজার সর্বোচ্চ সময়  
  `notification_maximum_play_time`
- EN: Per prayer  
  Before: প্রতি নামাজ  
  After: প্রতিটি নামাজ  
  `notification_per_prayer`
- EN: New start today: %1$s  
  Before: আজ নতুন শুরু: %1$s  
  After: আজকের নতুন শুরুর সময়: %1$s  
  `start_time_new_start_today`
- EN: %1$s start time  
  Before: %1$s শুরুর সময়  
  After: %1$s — শুরুর সময়  
  `start_time_start_time`
- EN: These change when each prayer STARTS. The adhan alarm, notifications, widgets, Today and tracking all use the adjusted time. To keep the real start time and add the masjid's congregation time instead, use Settings › Iqamah.  
  Before: এগুলো প্রতিটি নামাজের ওয়াক্ত শুরুর সময় বদলায়। আযান অ্যালার্ম, নোটিফিকেশন, উইজেট, আজ ও ট্র্যাকিং সবই সমন্বিত সময় ব্যবহার করে। আসল শুরুর সময় রেখে মসজিদের জামাতের সময় যোগ করতে চাইলে সেটিংস › ইকামত ব্যবহার করুন।  
  After: এগুলো প্রতিটি নামাজের ওয়াক্ত শুরুর সময় বদলায়। আযান অ্যালার্ম, নোটিফিকেশন, উইজেট, নামাজ পাতা ও ট্র্যাকিং সবই সমন্বিত সময় ব্যবহার করে। আসল শুরুর সময় রেখে মসজিদের জামাতের সময় যোগ করতে চাইলে সেটিংস › ইকামত ব্যবহার করুন।  
  `start_time_these_change_when_each_prayer`
- EN: Tap Update to download and install, or open Today for details.  
  Before: ডাউনলোড ও ইনস্টল করতে আপডেট চাপুন, অথবা বিস্তারিত জানতে আজ খুলুন।  
  After: ডাউনলোড ও ইনস্টল করতে আপডেট চাপুন, অথবা বিস্তারিত জানতে নামাজ পাতা খুলুন।  
  `update_worker_tap_update_to_download_and`
- EN: Times to show  
  Before: যে সময় দেখাবে  
  After: যে সময়গুলো দেখাবে  
  `widget_config_times_to_show`
- EN: Position in cell  
  Before: ঘরে অবস্থান  
  After: ঘরের ভেতরে অবস্থান  
  `widget_config_position_in_cell`
- EN: Estimated heading error  
  Before: আনুমানিক দিকের ত্রুটি  
  After: দিকের আনুমানিক ত্রুটি  
  `qibla_diag_err`
