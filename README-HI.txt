PERSONAL VIDEO WALLPAPER V1.0
लक्ष्य: OPPO F19 5G / Android 13

इस प्रोजेक्ट में Android का अपना WallpaperService इस्तेमाल होता है।
यह ऐप वीडियो को Wallpaper के रूप में चलाता है; किसी अलग wallpaper ऐप की जरूरत नहीं।

APK बनाने का आसान मुफ्त तरीका (मोबाइल से):
1. GitHub पर नया repository बनाएँ: PersonalVideoWallpaper
2. इस ZIP की सभी फाइलें repository में upload करें। ZIP को पहले extract करें।
3. GitHub repository में Actions tab खोलें।
4. "Build Android APK" workflow चुनें और "Run workflow" दबाएँ।
5. Build पूरा होने पर workflow run खोलें।
6. नीचे Artifacts में PersonalVideoWallpaper-debug डाउनलोड करें।
7. ZIP extract करके app-debug.apk फोन में इंस्टॉल करें।
8. पहली बार Android "Install unknown apps" की अनुमति माँगे तो केवल अपने डाउनलोड किए APK के लिए अनुमति दें।

ऐप इस्तेमाल:
1. ऐप खोलें और Select Video दबाएँ।
2. अपनी वीडियो चुनें।
3. Preview से जाँचें।
4. Loop ON/OFF चुनें।
5. Set Live Wallpaper दबाएँ और Android की सिस्टम स्क्रीन पर Apply करें।
6. Lock Screen विकल्प OPPO/ColorOS के सिस्टम picker पर निर्भर करेगा।

सीमाएँ:
- "Stop / Change Wallpaper" सिस्टम का wallpaper picker खोलता है; Android ऐप किसी अन्य मौजूदा wallpaper को चुपचाप हटाकर default नहीं चुन सकता।
- Lock Screen पर लाइव वीडियो का व्यवहार OPPO ColorOS के संस्करण/सिस्टम picker पर निर्भर है।
- वीडियो फ़ाइल फोन में उपलब्ध रहनी चाहिए। वीडियो हटाने या उसका access revoke करने पर wallpaper नहीं चल पाएगा।
- यह शुरुआती debug build है, Play Store release या signed production APK नहीं।
