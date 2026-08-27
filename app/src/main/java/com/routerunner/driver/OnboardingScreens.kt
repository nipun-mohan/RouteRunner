package com.routerunner.driver

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Night = Color(0xFF0B1533)
private val Electric = Color(0xFF4F6BFF)
private val Aqua = Color(0xFF38D6C7)
private val Cloud = Color(0xFFF5F7FC)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true; delay(2600); onFinished() }
    Box(Modifier.fillMaxSize().background(Night), contentAlignment = Alignment.Center) {
        AnimatedRouteGraphic(Modifier.fillMaxSize())
        AnimatedVisibility(visible, enter = fadeIn(tween(700)) + scaleIn(initialScale=.75f,animationSpec=tween(700))) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(82.dp).background(Electric,RoundedCornerShape(26.dp)),contentAlignment=Alignment.Center){Icon(Icons.Default.Route,null,Modifier.size(44.dp),Color.White)}
                Text("RouteRunner",Modifier.padding(top=18.dp),color=Color.White,fontSize=32.sp,fontWeight=FontWeight.Black)
                Text("From depot to doorstep—clearly.",color=Color.White.copy(.72f),fontSize=15.sp)
            }
        }
        LinearProgressIndicator(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(32.dp).fillMaxWidth(.45f).clip(CircleShape),color=Aqua,trackColor=Color.White.copy(.12f))
    }
}

@Composable
private fun AnimatedRouteGraphic(modifier: Modifier) {
    val transition=rememberInfiniteTransition(label="routeGraphic")
    val travel by transition.animateFloat(0f,1f,infiniteRepeatable(tween(3600,easing=LinearEasing),RepeatMode.Restart),label="travel")
    val glow by transition.animateFloat(.35f,.9f,infiniteRepeatable(tween(900),RepeatMode.Reverse),label="glow")
    BoxWithConstraints(modifier){
    Canvas(Modifier.fillMaxSize()){
        val p=Path().apply{moveTo(-30f,size.height*.72f);cubicTo(size.width*.25f,size.height*.65f,size.width*.2f,size.height*.35f,size.width*.52f,size.height*.42f);cubicTo(size.width*.78f,size.height*.48f,size.width*.67f,size.height*.2f,size.width+40f,size.height*.23f)}
        drawPath(p,Color.White.copy(.08f),style=Stroke(26f,cap=StrokeCap.Round));drawPath(p,Electric.copy(.55f),style=Stroke(5f,cap=StrokeCap.Round))
        val x=size.width*travel;val y=size.height*(.7f-.46f*travel+0.1f*kotlin.math.sin(travel*6.28f));drawCircle(Aqua.copy(glow),28f,Offset(x,y));drawCircle(Color.White,9f,Offset(x,y))
        listOf(.18f,.46f,.72f,.9f).forEachIndexed{i,f->drawCircle(listOf(Aqua,Color(0xFFFFB84D),Electric,Color(0xFFFF6B7A))[i].copy(if(travel>=f)1f else .35f),13f,Offset(size.width*f,size.height*(.68f-.42f*f)))}
    }
    val stage=when{travel<.25f->"Loading at depot";travel<.72f->"Delivering optimized stops";else->"Capturing proof & syncing"}
    Surface(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom=76.dp),shape=CircleShape,color=Color.White.copy(.12f)){Row(Modifier.padding(horizontal=16.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){Icon(if(travel<.25f)Icons.Default.Warehouse else if(travel<.72f)Icons.Default.LocalShipping else Icons.Default.Verified,null,tint=Aqua);Text("  $stage",color=Color.White,fontWeight=FontWeight.Bold)}}
    }
}

@Composable
fun LanguageScreen(onSelect:(String)->Unit){
    val languages=listOf(Triple("English","Continue in English","EN"),Triple("हिन्दी","हिंदी में जारी रखें","हि"),Triple("ಕನ್ನಡ","ಕನ್ನಡದಲ್ಲಿ ಮುಂದುವರಿಸಿ","ಕ"),Triple("தமிழ்","தமிழில் தொடரவும்","த"),Triple("Français","Continuer en français","FR"),Triple("Español","Continuar en español","ES"))
    OnboardingFrame(icon=Icons.Default.Translate,title="Your route, your language",subtitle="Choose the language you’re most comfortable using."){
        LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(bottom=24.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){items(languages){(name,sub,badge)->SelectionCard(badge,name,sub){onSelect(name)}}}
    }
}

@Composable
fun IndustryScreen(language:String,onSelect:(String)->Unit,onBack:()->Unit){
    val options=listOf("Courier & Postal" to Icons.Default.LocalShipping,"Food & Grocery" to Icons.Default.Restaurant,"Field Services" to Icons.Default.Build,"Healthcare Logistics" to Icons.Default.MedicalServices,"Fleet & Trucking" to Icons.Default.FireTruck,"Waste & Recycling" to Icons.Default.Recycling,"School Transport" to Icons.Default.DirectionsBus,"Something else" to Icons.Default.MoreHoriz)
    val c=localized(language)
    OnboardingFrame(icon=Icons.Default.BusinessCenter,title=c.industryTitle,subtitle=c.industrySubtitle,onBack=onBack){LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(bottom=24.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){items(options){(label,icon)->SelectionCard("",label,c.personalize,icon){onSelect(label)}}}}
}

@Composable
private fun OnboardingFrame(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,subtitle:String,onBack:(()->Unit)?=null,content:@Composable ColumnScope.()->Unit){
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFF7F4FF),Color(0xFFF1FAFF),Color(0xFFF7FFF9)))).statusBarsPadding().padding(horizontal=20.dp)){
        Box(Modifier.height(48.dp).fillMaxWidth()){onBack?.let{IconButton(it,Modifier.align(Alignment.CenterStart)){Icon(Icons.AutoMirrored.Filled.ArrowBack,null)}}}
        Surface(shape=RoundedCornerShape(17.dp),color=Electric.copy(.12f)){Icon(icon,null,Modifier.padding(12.dp).size(27.dp),Electric)}
        Text(title,Modifier.padding(top=14.dp),fontSize=26.sp,lineHeight=30.sp,fontWeight=FontWeight.Black,color=Night)
        Text(subtitle,Modifier.padding(top=6.dp,bottom=16.dp),fontSize=14.sp,color=Color(0xFF687086))
        content()
    }
}

@Composable
private fun SelectionCard(badge:String,title:String,subtitle:String,icon:androidx.compose.ui.graphics.vector.ImageVector?=null,onClick:()->Unit){
    val palette=listOf(Color(0xFF5B6CFF),Color(0xFF00A98F),Color(0xFFFF8A3D),Color(0xFFE64D8D),Color(0xFF8B5CF6),Color(0xFF00A7D6));val accent=palette[kotlin.math.abs(title.hashCode())%palette.size]
    Surface(Modifier.fillMaxWidth().clickable(onClick=onClick),shape=RoundedCornerShape(17.dp),color=Color.White,shadowElevation=1.dp,border=androidx.compose.foundation.BorderStroke(1.dp,accent.copy(.18f))){Row(Modifier.padding(horizontal=13.dp,vertical=11.dp),verticalAlignment=Alignment.CenterVertically){
        Box(Modifier.size(46.dp).background(Brush.linearGradient(listOf(accent.copy(.18f),accent.copy(.07f))),RoundedCornerShape(14.dp)),contentAlignment=Alignment.Center){if(icon!=null)Icon(icon,null,tint=accent)else Text(badge,color=accent,fontWeight=FontWeight.Black)}
        Column(Modifier.padding(horizontal=13.dp).weight(1f)){Text(title,fontSize=17.sp,fontWeight=FontWeight.Bold,color=Night);Text(subtitle,fontSize=12.sp,color=Color(0xFF8A91A2))}
        Surface(shape=CircleShape,color=accent.copy(.1f)){Icon(Icons.Default.ArrowForward,null,Modifier.padding(8.dp).size(18.dp),tint=accent)}
    }}
}

@Composable
fun MobileLoginScreen(language:String,error:Boolean,onContinue:(String)->Unit,onBack:()->Unit){
    var phone by remember{mutableStateOf("")}
    Box(Modifier.fillMaxSize().background(Night)){
        AnimatedRouteGraphic(Modifier.fillMaxWidth().height(390.dp))
        IconButton(onBack,Modifier.statusBarsPadding().padding(12.dp)){Icon(Icons.AutoMirrored.Filled.ArrowBack,null,tint=Color.White)}
        val c=localized(language);Surface(Modifier.align(Alignment.BottomCenter).fillMaxWidth(),shape=RoundedCornerShape(topStart=34.dp,topEnd=34.dp),color=Color.White){Column(Modifier.navigationBarsPadding().padding(26.dp)){
            Text(c.phoneTitle,fontSize=29.sp,fontWeight=FontWeight.Black,color=Night);Text(c.phoneSubtitle,Modifier.padding(top=7.dp),color=Color(0xFF6F778A))
            OutlinedTextField(phone,{phone=it.filter(Char::isDigit).take(10)},Modifier.fillMaxWidth().padding(top=24.dp),prefix={Text("+91  ",fontWeight=FontWeight.Bold)},label={Text("Mobile number")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Phone),singleLine=true,shape=RoundedCornerShape(17.dp),isError=error)
            if(error)Text("Enter a valid 10-digit mobile number",color=MaterialTheme.colorScheme.error,fontSize=12.sp)
            Button({onContinue(phone)},Modifier.fillMaxWidth().padding(top=18.dp).height(58.dp),shape=RoundedCornerShape(18.dp),colors=ButtonDefaults.buttonColors(containerColor=Electric)){Text(c.sendOtp,fontWeight=FontWeight.Black);Spacer(Modifier.width(8.dp));Icon(Icons.Default.ArrowForward,null)}
            Text("By continuing, you agree to our Terms & Privacy Policy",Modifier.fillMaxWidth().padding(top=18.dp),textAlign=TextAlign.Center,fontSize=11.sp,color=Color(0xFF9AA0AF))
        }}
    }
}

@Composable
fun OtpScreen(language:String,phone:String,error:Boolean,onVerify:(String)->Unit,onBack:()->Unit){
    var otp by remember{mutableStateOf("")};var seconds by remember{mutableIntStateOf(30)}
    LaunchedEffect(seconds){if(seconds>0){delay(1000);seconds--}}
    val c=localized(language);OnboardingFrame(Icons.Default.MarkEmailRead,c.otpTitle,"${c.otpSubtitle} +91 $phone.",onBack){
        OutlinedTextField(otp,{otp=it.filter(Char::isDigit).take(4)},Modifier.fillMaxWidth(),label={Text("One-time password")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.NumberPassword),singleLine=true,shape=RoundedCornerShape(18.dp),isError=error,textStyle=LocalTextStyle.current.copy(fontSize=25.sp,letterSpacing=12.sp,textAlign=TextAlign.Center))
        Button({onVerify(otp)},Modifier.fillMaxWidth().padding(top=18.dp).height(58.dp),enabled=otp.length==4,shape=RoundedCornerShape(18.dp),colors=ButtonDefaults.buttonColors(containerColor=Electric)){Text("Verify and continue",fontWeight=FontWeight.Black)}
        Text(if(seconds>0)"Resend code in 0:${seconds.toString().padStart(2,'0')}" else "Resend code",Modifier.fillMaxWidth().padding(top=20.dp).clickable(enabled=seconds==0){seconds=30},textAlign=TextAlign.Center,color=Electric,fontWeight=FontWeight.Bold)
        Text("Demo OTP: any 4 digits",Modifier.fillMaxWidth().padding(top=10.dp),textAlign=TextAlign.Center,fontSize=12.sp,color=Color.Gray)
    }
}

private data class LocalCopy(val industryTitle:String,val industrySubtitle:String,val personalize:String,val phoneTitle:String,val phoneSubtitle:String,val sendOtp:String,val otpTitle:String,val otpSubtitle:String)
private fun localized(language:String)=when(language){
    "हिन्दी"->LocalCopy("आप क्या पहुँचाते हैं?","हम स्टॉप और डिलीवरी प्रमाण को आपके काम के अनुसार बनाएँगे।","चुनने के लिए टैप करें","अपना मोबाइल नंबर दर्ज करें","हम सत्यापन के लिए एक OTP भेजेंगे।","OTP भेजें","अपने संदेश देखें","भेजा गया 4 अंकों का कोड दर्ज करें:")
    "ಕನ್ನಡ"->LocalCopy("ನೀವು ಏನು ಸಾಗಿಸುತ್ತೀರಿ?","ನಿಮ್ಮ ಕೆಲಸಕ್ಕೆ ತಕ್ಕಂತೆ ಅನುಭವವನ್ನು ರೂಪಿಸುತ್ತೇವೆ.","ಆಯ್ಕೆ ಮಾಡಲು ಟ್ಯಾಪ್ ಮಾಡಿ","ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ","ಪರಿಶೀಲನೆಗಾಗಿ OTP ಕಳುಹಿಸುತ್ತೇವೆ.","OTP ಕಳುಹಿಸಿ","ಸಂದೇಶ ಪರಿಶೀಲಿಸಿ","ಕಳುಹಿಸಿದ 4 ಅಂಕಿಯ ಕೋಡ್ ನಮೂದಿಸಿ:")
    "தமிழ்"->LocalCopy("நீங்கள் எதை எடுத்துச் செல்கிறீர்கள்?","உங்கள் பணிக்கேற்ப அனுபவத்தை அமைப்போம்.","தேர்ந்தெடுக்க தட்டவும்","மொபைல் எண்ணை உள்ளிடவும்","சரிபார்க்க OTP அனுப்புவோம்.","OTP அனுப்பு","செய்திகளைப் பார்க்கவும்","அனுப்பிய 4 இலக்க குறியீட்டை உள்ளிடவும்:")
    "Français"->LocalCopy("Que transportez-vous ?","Nous adapterons les arrêts et les preuves à votre activité.","Touchez pour choisir","Votre numéro de mobile","Nous enverrons un code de vérification.","Envoyer le code","Consultez vos messages","Saisissez le code à 4 chiffres envoyé au")
    "Español"->LocalCopy("¿Qué transportas?","Adaptaremos las paradas y comprobantes a tu trabajo.","Toca para elegir","Tu número de móvil","Enviaremos un código de verificación.","Enviar código","Revisa tus mensajes","Introduce el código de 4 dígitos enviado a")
    else->LocalCopy("What do you move?","We’ll tailor stop details and proof requirements.","Tap to personalize","Let’s get you moving","We’ll send a one-time code to verify your number.","Send OTP","Check your messages","Enter the 4-digit code sent to")
}
