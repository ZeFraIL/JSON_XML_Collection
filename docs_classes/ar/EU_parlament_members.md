# وصف الكلاس: EU_parlament_members

## 1. معلومات عامة
*   **اسم الكلاس:** `EU_parlament_members`
*   **النوع:** Activity (`AppCompatActivity`)
*   **الغرض:** ينزل قائمة أعضاء البرلمان الأوروبي بتنسيق XML مع ترويسة `Accept: application/xml, text/xml`، يحللها عبر `XmlPullParser` في الخلفية (`ExecutorService`)، ويفتح صفحة العضو الرسمية عبر **Chrome Custom Tabs**.
*   **التفاعل:** يبدأ من `MainActivity` ويستخدم `Member` و`CustomTabsIntent`.

## 2. الدوال الرئيسية
*   **`startParse()` / `fetchAndParseMembers()` / `parseXml(InputStream)`**: الجلب والتحليل دون حجب واجهة المستخدم.
*   **`openMemberProfile(Member)`**: فتح الملف الشخصي في Chrome Custom Tabs مع بديل للمتصفح الافتراضي.
*   **`onDestroy()`**: تحرير موارد `executor` و`mainHandler`.
