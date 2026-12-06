# Project එකෙ වැඩ අයෙ පටන් ගන්න කලින් කියවන්න.



# Present Me Requirement

මෙ system එක සරලව හසුරවන්න පුලුවම් එකක් වෙන්න ඔනෙ.... lap එකයි phone එකයි දෙකම එකවර බෑ හසුරවන්න..... මම එක නිසා තීරනය කරා web portal එක cancel කරලා Presence Me App එකෙම  Lecture ට lecturer log එකකුයි, student ට student login එකකුයි හදන්න... Admin ට විතරක් , Admin web portal එකක් හදන්න....

එතකොට lec කෙනෙක් Wifi, GPS,BLE දාලා Qr එකක් app එකෙන් හදාගත්තොත්, එක download කරගෙන ,එයගෙ laptop එකට කුමනහෝ ක්‍රමයකින් share කරගෙන projector එකේ display කරනවා ලමයින්ට ඉන්න තැන ඉදන්ම එක ,scan කරගන්න.

1\) Ensuring Presence Inside the Lecture Hall (Proximity Check)

BLE කියලා කියන්නෙ, ලමයා ඉන්නෙ lecture hall එකෙද කියලා තහවුරු කරගන්න ගත්ත ක්‍රමයක්, GPS or Uni WIFI චෙක් කරනවා වෙනුවට.  

Lecturer ගෙ phone එකෙ bluetooth range එක ලමයගෙ phone එකටත් අහු උනොත් විතරයි, attendance mark වෙන්නෙ.

හැබැයි BLE method එක හරහා QR එකක් generate කරගත්තොත් ඒක කොහෙවත් share කරන්න දෙන් නෑ....ss ගහන්න දෙන්නෙත් නෑ lecturer ට ලමයි අතර share කරන්න..... ඒ method එකෙන් QR එකක්  generate වෙද්දී BLE ක්‍රියාවලියට අදාල  lecturer ගෙ phone එකෙ infrastructure එකත් හදාගෙන තමයි generate වෙන්නෙ...

Lecture එක ඉවරුනාම ,lecturer app එකෙන් BLE ක්‍රමයට QR එකක් හදාගන්නවා.. ලමයි එනවා පෝලිමට lecture ලගට, lecturer  ගෙ phone screen එකේ QR එක ලමයට පෙන්නනවා ලගට ආපුවම . එතකොට ලමයි ඒ QR එක scanner කරන අතර තුර lecturer BLE එකත් check කරනවා . හරිනම් attending mark කරලා DB එක ට යවනවා ,ලමයින්ගෙ phone එකෙ  mobile data හරහා.

මෙතනදි lecturer තමා එයගෙ phone එක අල්ලන් ඉන්නෙ, students ලා එයා ලගට ඇවිත් පොලිමට QR එක scanner කරනකන්.

මොන ක්‍රමයට Qr එකක් ගන්න ගියත් , Create new QR කියන option එක යටතේ යන්න ඔනේ.. QR එකක් නිර්මාණය කරගනිද්දී lecturer method තුනෙන් එකක් තෝරාගත යුතුයි... මැදදී වෙනස් කරන්න බෑ...එහෙනම් අයේ අලුත් එකක් නිර්මානය කරගන්න ඔනේ.. ඒත් එකම lecturer එකට QR දෙකක් තියෙන්න බෑ... option තුනක් දීලා තියන්නෙ GPS ක්‍රමේ සහ Uni wifi ක්‍රම දෙකම fail වෙලා තිබ්බොත් කියලා තමා තවත් option එකක්විදිහට BLE එක දීලා තියන්නෙ ..

![](MyUtil/readImgs/Screenshot2026-11-16170130.png)

![](MyUtil/readImgs/Screenshot2026-12-06101207.png)

2\) Time-Expiring & Dynamic QR Codes

/////……………………….

3\) Preventing Proxy Attendance & Device Sharing

* The Problem: A student logs into their account on a friend's phone to scan the QR code for them.  
* The Solution — Device Binding: When a student logs into the "Present" app for the first time, bind their user account to that specific smartphone's hardware identifier (Android ID).  
* Implementation: Store this mapping in your backend database. If user $X$ tries to log in on device $B$ while already bound to device $A$, the app should reject the login or prompt for department admin approval to reset the device binding. This strictly enforces a 1-student-to-1-device policy.

![](MyUtil/readImgs/Screenshot2026-11-16162421.png)
![](MyUtil/readImgs/Screenshot2026-11-16162452.png)  
\> Android ID එක අසමාන උනත් log වෙන්න දෙන්න… notification එකකින් පෙන්වන්න අසමානයි කියලා… scan කරන එක reject කරන්න

![][MyUtil/readImgs/Screenshot2026-11-17181548.png]

## Generate & Manage QR

QR generate කළාට පස්සේ Lecturerට:

\- Generated QRs list එකක් විදිහට බලන්න.(QR History එකේ Lecturer generate කරපු sessions පෙන්වන්න ඕනේ. )  
\- QR එකේ session details බලන්න.  
\- QR එක Activate කරන්න.  
\- QR එක Deactivate කරන්න.  
\- Expiration time එක පසු වූ විට QR එක automatically expire කරන්න.  
\- Expired QR එකක Attendances බලන්න(Lecturer expired QR එකක් click කළාම Attendance Details screen එකට යන්න ඕනේ. )  
	Present Students,Not Attended Students Only..

# DB එක

DB Server :  [Enzonic Databases](https://databases.enzonic.com/dashboard)  
lakshanayomal@gmail.com 

**This system ER : https://canva.link/8i2svauox5fxokt**

## දැනට db එකේ තියන example data ගන්න දුන්නු prompt එක 👇👇👇

Give example data for testing 

First safely delete existing data of the entire db. 

**Add 3 faculties in the following structure and its departments as well as degree programmes.**

**Faculty of Computing**

* Department of Computer and Data Science  
  * BSc (Hons) in Data Science  
  * BSc (Hons) Artificial Intelligence  
* Department of Software Engineering and Computer Security  
  * BSc (Hons) Software Engineering  
  * BSc (Hons) Computer Networks

**Faculty of Business**

* Department of Management  
  * BSc in Business Management (Human Resource Management)  
  * Bachelor of Business: Management and Innovation & Supply Chain and Logistics Management. 

**Faculty of Engineering**

* Department of Electrical, Electronic & Systems Engineering   
  * BEng (Hons) Electronic and Computer Engineering  
  * BEng (Hons) Electronic and Computer Engineering   
* Department of Civil Engineering  
  * BSc Engineering Honours in Civil Engineering

\#each degrees  programs must be at least 10 subjects  
   
\#Add 10 lecturers , 50 students , 3 admins.  
\#add sufficient amount of semesters ,Attendance Sessions,Student Lists,Attendances, Batches, Registered\_Devices as suitable.  

# Lecturer ගෙ Main dashboard එකෙ btns 3ක් තියනවා…එවාතියෙන්න ඔනෙ පිලිවෙල 


* Create New QR \- අලුත් QR session එකක් හදන්න \|  
* QR History         \- කලින් generate කරපු QR sessions බලන්න \|  
* Logout                \- Logout වෙන්න \|

## Create New QR btn  එක click කරාම පහල new activity එකට redirect කරනවා.... එකේ තියෙන්න ඔනෙ විස්තර පහල ඒවා.

* Student Batch:       2022/2023  
* Academic Year : 2024/2025  
* Semester:            Semester 1  
* Degree:              BSc (Hons) Software Engineering  
* Subject:             Software Engineering  
*   
* Lecture Start Time:  08:00 AM  
* Lecture End Time:    10:00 AM  
*   
* QR Expires At:       08:30 AM

         \[ Generate QR btn \]

# Export Attendance as Excel sheet

Export attendance sheet එකක තිබිය යුතු දේවල්.

* University / Faculty Details  
* Subject Name  
* Degree Programme  
* Batch  
* Semester  
* Lecture Date & Time  
* Lecturer Name  
* Total Students  
* Present Count  
* Absent Count  
* Student Attendance List

# Important facts must be considered before the backend is run. 

Connect වුනු wifi router එකෙන් , අපෙ device එකට දෙන IP එක ගන්න ඔනෙ (ipconfig). ඒක මෙන්න මේ file එකට update කරන්න

java/edu/lakshaned/presencemeapp/ApiConfig.java

![](MyUtil/readImgs/Screenshot2026-12-06101549.png)

අනිවාර්‍යෙන් springbot backend එක run කරද්දී private network කියලා දාන්න.

![](MyUtil/readImgs/Screenshot2026-12-05225308.png)


# සියලුම branches main එකට merge කරලා තියන්නෙ.... ඒකියන්නෙ main එක දැන් මුලු ඔක්කොම features වලින් updated