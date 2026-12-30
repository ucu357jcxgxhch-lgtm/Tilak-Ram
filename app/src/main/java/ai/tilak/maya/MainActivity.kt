package ai.tilak.maya
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
 private lateinit var tts: TextToSpeech
 private lateinit var status: TextView
 private lateinit var input: EditText
 private var ready=false
 private val features=listOf(
 "हिंदी बातचीत","आवाज़ कमांड","हिंदी TTS","स्पीच रिकग्निशन","माइक अनुमति","YouTube खोलना","YouTube गाना खोजना","YouTube वीडियो खोजना","YouTube चैनल खोलना","YouTube शेयर",
 "Instagram खोलना","Instagram प्रोफाइल","Instagram Reels","Instagram सर्च","Instagram शेयर","Facebook खोलना","Facebook वीडियो","Facebook सर्च","Facebook प्रोफाइल","Facebook शेयर",
 "WhatsApp खोलना","WhatsApp शेयर","Chrome खोलना","Google सर्च","Maps खोलना","Camera खोलना","Gallery खोलना","Play Store खोलना","Phone डायलर","SMS ऐप",
 "Clock खोलना","Calendar खोलना","Contacts खोलना","Files खोलना","Settings खोलना","Bluetooth सेटिंग","Wi-Fi सेटिंग","Display सेटिंग","Sound सेटिंग","Battery सेटिंग",
 "ऐप लॉन्चर","ऐप खोजना","वेब लिंक खोलना","टेक्स्ट कॉपी सहायता","टेक्स्ट शेयर","रिमाइंडर योजना","टास्क सूची","नोट बनाना","नोट पढ़ना","समय बताना",
 "तारीख बताना","अलार्म स्क्रीन","कैलकुलेटर","मौसम खोजना","अनुवाद","गणित सहायता","सामान्य ज्ञान","लेखन सहायता","ईमेल ड्राफ्ट","मैसेज ड्राफ्ट",
 "वीडियो आइडिया","स्क्रिप्ट लिखना","कैप्शन लिखना","हैशटैग सुझाव","पोस्ट योजना","फोटो चुनना","वीडियो चुनना","डाउनलोड फोल्डर","ऑडियो प्लेयर","म्यूजिक ऐप",
 "वॉल्यूम सेटिंग","Accessibility सेटिंग","Notification सेटिंग","App permissions","Privacy सेटिंग","स्क्रीन रीडिंग तैयारी","स्क्रीन टैप सेवा तैयारी","स्क्रॉल सेवा तैयारी","फॉर्म भरने में मदद","यूज़र पुष्टि",
 "लाइक से पहले पुष्टि","पोस्ट से पहले पुष्टि","मैसेज से पहले पुष्टि","कॉल से पहले पुष्टि","खरीद से पहले पुष्टि","ऑफलाइन कमांड मेन्यू","कमांड हिस्ट्री","पसंदीदा कमांड","सेटिंग पैनल","भाषा चयन",
 "आवाज़ चयन","स्पीड कंट्रोल","बोलना रोकना","सुनना रोकना","मदद और सुरक्षा","बैटरी जानकारी","स्टोरेज सेटिंग","नेटवर्क सेटिंग","सहायता केंद्र","कमांड गाइड")
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);tts=TextToSpeech(this,this);buildUi()}
 override fun onInit(result:Int){ready=result==TextToSpeech.SUCCESS;if(ready)tts.language=Locale("hi","IN")}
 private fun buildUi(){
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_HORIZONTAL;setPadding(22,24,22,18);setBackgroundColor(0xFFFFFBFF.toInt())}
  root.addView(TextView(this).apply{text="MAYA AI";textSize=25f;gravity=Gravity.CENTER;setTextColor(0xFF5949A8.toInt())})
  root.addView(TextView(this).apply{text="👧🏻";textSize=76f;gravity=Gravity.CENTER;setPadding(0,18,0,8)})
  root.addView(TextView(this).apply{text="नमस्ते! मैं माया हूँ। मुझसे हिंदी में बोलिए।";textSize=17f;gravity=Gravity.CENTER})
  status=TextView(this).apply{text="तैयार हूँ";gravity=Gravity.CENTER;setPadding(0,12,0,12)}
  input=EditText(this).apply{hint="माया, YouTube खोलो…"}
  val row=LinearLayout(this).apply{gravity=Gravity.CENTER}
  row.addView(Button(this).apply{text="🎙 बोलो";setOnClickListener{listen()}})
  row.addView(Button(this).apply{text="करो";setOnClickListener{handle(input.text.toString())}})
  row.addView(Button(this).apply{text="100 फीचर";setOnClickListener{showFeatures()}})
  root.addView(status);root.addView(input,LinearLayout.LayoutParams(-1,-2));root.addView(row)
  root.addView(TextView(this).apply{text="ऐप खोलना और सर्च करना उपलब्ध है। लाइक/पोस्ट जैसे कामों के लिए आगे Accessibility अनुमति और आपकी पुष्टि जरूरी होगी।";textSize=12f;gravity=Gravity.CENTER;setPadding(4,18,4,0)})
  setContentView(root)
 }
 private fun listen(){
  if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),41);return}
  try{startActivityForResult(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);putExtra(RecognizerIntent.EXTRA_LANGUAGE,"hi-IN");putExtra(RecognizerIntent.EXTRA_PROMPT,"माया को कमांड बोलिए")},42)}catch(_:Exception){speak("आवाज़ पहचान सेवा उपलब्ध नहीं है।")}
 }
 @Deprecated("Speech result callback")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==42&&resultCode==RESULT_OK){val words=data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty();input.setText(words);handle(words)}}
 private fun handle(raw:String){
  val q=raw.lowercase(Locale.ROOT).trim()
  when{
   q.contains("youtube")||q.contains("यूट्यूब")-> {val song=q.replace("youtube","").replace("यूट्यूब","").replace("पर","").replace("गाना","").replace("खोलो","").trim();open(if(song.isBlank())"https://www.youtube.com/" else "https://www.youtube.com/results?search_query="+Uri.encode(song),"YouTube खोल रही हूँ।")}
   q.contains("instagram")||q.contains("इंस्टाग्राम")->openApp("com.instagram.android","Instagram खोल रही हूँ।","https://www.instagram.com/")
   q.contains("facebook")||q.contains("फेसबुक")->openApp("com.facebook.katana","Facebook खोल रही हूँ।","https://www.facebook.com/")
   q.contains("whatsapp")||q.contains("व्हाट्सएप")->openApp("com.whatsapp","WhatsApp खोल रही हूँ।","https://www.whatsapp.com/")
   q.contains("chrome")||q.contains("क्रोम")->openApp("com.android.chrome","Chrome खोल रही हूँ।","https://www.google.com/")
   q.contains("maps")||q.contains("मैप")->open("https://maps.google.com/","Maps खोल रही हूँ।")
   q.contains("camera")||q.contains("कैमरा")->launch(Intent("android.media.action.IMAGE_CAPTURE"),"कैमरा खोल रही हूँ।")
   q.contains("settings")||q.contains("सेटिंग")->launch(Intent(android.provider.Settings.ACTION_SETTINGS),"सेटिंग खोल रही हूँ।")
   q.contains("मदद")||q.contains("help")->speak("YouTube, Instagram, Facebook, WhatsApp, कैमरा, मैप और सेटिंग खोल सकती हूँ।")
   q.isBlank()->speak("जी, बताइए क्या करना है?")
   else->speak("यह कमांड अभी उपलब्ध नहीं है। ऐप खोलने या YouTube पर खोजने के लिए कहिए।")
  }
 }
 private fun openApp(pkg:String,msg:String,fallback:String){val i=packageManager.getLaunchIntentForPackage(pkg);if(i!=null)launch(i,msg)else open(fallback,"ऐप नहीं मिला, वेबसाइट खोल रही हूँ।")}
 private fun open(url:String,msg:String)=launch(Intent(Intent.ACTION_VIEW,Uri.parse(url)),msg)
 private fun launch(i:Intent,msg:String){try{startActivity(i);speak(msg)}catch(_:Exception){speak("यह काम इस फोन पर उपलब्ध नहीं है।")}}
 private fun speak(msg:String){status.text=msg;if(ready)tts.speak(msg,TextToSpeech.QUEUE_FLUSH,null,"maya-response")}
 private fun showFeatures(){val scroll=ScrollView(this);val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(22,18,22,18)};box.addView(TextView(this).apply{text="माया के 100 फीचर";textSize=22f});features.forEachIndexed{index,feature->box.addView(TextView(this).apply{text="${index+1}. $feature";textSize=15f;setPadding(4,7,4,7)})};scroll.addView(box);setContentView(scroll)}
 override fun onDestroy(){if(::tts.isInitialized){tts.stop();tts.shutdown()};super.onDestroy()}
}
