# תיאור המחלקה: EU_parlament_members

## 1. מידע כללי
*   **שם המחלקה:** `EU_parlament_members`
*   **סוג:** Activity (`AppCompatActivity`)
*   **תפקיד:** מורידה את רשימת חברי הפרלמנט האירופי בפורמט XML, מנתחת באמצעות `XmlPullParser`, מציגה ברשימה ופותחת את דף הפרופיל הרשמי באמצעות **Chrome Custom Tabs**.
*   **אינטראקציה:** מופעלת מ-`MainActivity`; משתמשת ב-`Member` וב-`CustomTabsIntent`.

## 2. מתודות עיקריות
*   **`startParse()` / `fetchAndParseMembers()`**: שולחת בקשת HTTP עם כותרת `Accept: application/xml, text/xml` ומנתחת ברקע באמצעות `ExecutorService`.
*   **`parseXml(InputStream)`**: קריאת התגיות `<mep>`, `<id>`, `<fullName>`, `<country>`, `<politicalGroup>`, `<nationalPoliticalGroup>`.
*   **`openMemberProfile(Member)`**: פותחת את `https://www.europarl.europa.eu/meps/en/<id>` ב-Chrome Custom Tabs (עם גיבוי לדפדפן רגיל).
*   **`onDestroy()`**: עצירת `executor` וניקוי `mainHandler`.
