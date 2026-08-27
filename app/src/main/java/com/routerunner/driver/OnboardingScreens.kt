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
    LaunchedEffect(Unit) { visible = true; delay(1900); onFinished() }
    Box(Modifier.fillMaxSize().background(Night), contentAlignment = Alignment.Center) {
        AnimatedRouteGraphic(Modifier.fillMaxSize())
        AnimatedVisibility(visible, enter = fadeIn(tween(700)) + scaleIn(initialScale=.75f,animationSpec=tween(700))) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(82.dp).background(Electric,RoundedCornerShape(26.dp)),contentAlignment=Alignment.Center){Icon(Icons.Default.Route,null,Modifier.size(44.dp),Color.White)}
                Text("RouteRunner",Modifier.padding(top=18.dp),color=Color.White,fontSize=32.sp,fontWeight=FontWeight.Black)
                Text("Move smarter. Deliver calmer.",color=Color.White.copy(.65f),fontSize=15.sp)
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
    Canvas(modifier){
        val p=Path().apply{moveTo(-30f,size.height*.72f);cubicTo(size.width*.25f,size.height*.65f,size.width*.2f,size.height*.35f,size.width*.52f,size.height*.42f);cubicTo(size.width*.78f,size.height*.48f,size.width*.67f,size.height*.2f,size.width+40f,size.height*.23f)}
        drawPath(p,Color.White.copy(.08f),style=Stroke(26f,cap=StrokeCap.Round));drawPath(p,Electric.copy(.55f),style=Stroke(5f,cap=StrokeCap.Round))
        val x=size.width*travel;val y=size.height*(.7f-.46f*travel+0.1f*kotlin.math.sin(travel*6.28f));drawCircle(Aqua.copy(glow),20f,Offset(x,y));drawCircle(Color.White,7f,Offset(x,y))
        listOf(.18f,.46f,.72f,.9f).forEachIndexed{i,f->drawCircle(listOf(Aqua,Color(0xFFFFB84D),Electric,Color(0xFFFF6B7A))[i].copy(.7f),10f,Offset(size.width*f,size.height*(.68f-.42f*f)))}
    }
}

@Composable
fun LanguageScreen(onSelect:(String)->Unit){
    val languages=listOf(Triple("English","Continue in English","EN"),Triple("हिन्दी","हिंदी में जारी रखें","हि"),Triple("ಕನ್ನಡ","ಕನ್ನಡದಲ್ಲಿ ಮುಂದುವರಿಸಿ","ಕ"),Triple("தமிழ்","தமிழில் தொடரவும்","த"),Triple("Français","Continuer en français","FR"),Triple("Español","Continuar en español","ES"))
    OnboardingFrame(icon=Icons.Default.Translate,title="Your route, your language",subtitle="Choose the language you’re most comfortable using."){
        LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)){items(languages){(name,sub,badge)->SelectionCard(badge,name,sub){onSelect(name)}}}
    }
}

@Composable
fun IndustryScreen(onSelect:(String)->Unit,onBack:()->Unit){
    val options=listOf("Courier & Postal" to Icons.Default.LocalShipping,"Food & Grocery" to Icons.Default.Restaurant,"Field Services" to Icons.Default.Build,"Healthcare Logistics" to Icons.Default.MedicalServices,"Fleet & Trucking" to Icons.Default.FireTruck,"Waste & Recycling" to Icons.Default.Recycling,"School Transport" to Icons.Default.DirectionsBus,"Something else" to Icons.Default.MoreHoriz)
    OnboardingFrame(icon=Icons.Default.BusinessCenter,title="What do you move?",subtitle="We’ll tailor stop details and proof requirements.",onBack=onBack){LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)){items(options){(label,icon)->SelectionCard("",label,"Tap to personalize",icon){onSelect(label)}}}}
}

@Composable
private fun OnboardingFrame(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,subtitle:String,onBack:(()->Unit)?=null,content:@Composable ColumnScope.()->Unit){
    Column(Modifier.fillMaxSize().background(Cloud).statusBarsPadding().padding(horizontal=22.dp)){
        Box(Modifier.height(68.dp).fillMaxWidth()){onBack?.let{IconButton(it,Modifier.align(Alignment.CenterStart)){Icon(Icons.AutoMirrored.Filled.ArrowBack,null)}}}
        Surface(shape=RoundedCornerShape(22.dp),color=Electric.copy(.1f)){Icon(icon,null,Modifier.padding(16.dp).size(30.dp),Electric)}
        Text(title,Modifier.padding(top=22.dp),fontSize=29.sp,lineHeight=33.sp,fontWeight=FontWeight.Black,color=Night)
        Text(subtitle,Modifier.padding(top=8.dp,bottom=24.dp),fontSize=15.sp,color=Color(0xFF687086))
        content()
    }
}

@Composable
private fun SelectionCard(badge:String,title:String,subtitle:String,icon:androidx.compose.ui.graphics.vector.ImageVector?=null,onClick:()->Unit){
    Surface(Modifier.fillMaxWidth().clickable(onClick=onClick),shape=RoundedCornerShape(18.dp),color=Color.White,shadowElevation=2.dp){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
        Box(Modifier.size(48.dp).background(Electric.copy(.1f),RoundedCornerShape(15.dp)),contentAlignment=Alignment.Center){if(icon!=null)Icon(icon,null,tint=Electric)else Text(badge,color=Electric,fontWeight=FontWeight.Black)}
        Column(Modifier.padding(horizontal=13.dp).weight(1f)){Text(title,fontSize=17.sp,fontWeight=FontWeight.Bold,color=Night);Text(subtitle,fontSize=12.sp,color=Color(0xFF8A91A2))}
        Icon(Icons.Default.ArrowForward,null,tint=Electric)
    }}
}

@Composable
fun MobileLoginScreen(error:Boolean,onContinue:(String)->Unit,onBack:()->Unit){
    var phone by remember{mutableStateOf("")}
    Box(Modifier.fillMaxSize().background(Night)){
        AnimatedRouteGraphic(Modifier.fillMaxWidth().height(390.dp))
        IconButton(onBack,Modifier.statusBarsPadding().padding(12.dp)){Icon(Icons.AutoMirrored.Filled.ArrowBack,null,tint=Color.White)}
        Surface(Modifier.align(Alignment.BottomCenter).fillMaxWidth(),shape=RoundedCornerShape(topStart=34.dp,topEnd=34.dp),color=Color.White){Column(Modifier.navigationBarsPadding().padding(26.dp)){
            Text("Let’s get you moving",fontSize=29.sp,fontWeight=FontWeight.Black,color=Night);Text("We’ll send a one-time code to verify your number.",Modifier.padding(top=7.dp),color=Color(0xFF6F778A))
            OutlinedTextField(phone,{phone=it.filter(Char::isDigit).take(10)},Modifier.fillMaxWidth().padding(top=24.dp),prefix={Text("+91  ",fontWeight=FontWeight.Bold)},label={Text("Mobile number")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Phone),singleLine=true,shape=RoundedCornerShape(17.dp),isError=error)
            if(error)Text("Enter a valid 10-digit mobile number",color=MaterialTheme.colorScheme.error,fontSize=12.sp)
            Button({onContinue(phone)},Modifier.fillMaxWidth().padding(top=18.dp).height(58.dp),shape=RoundedCornerShape(18.dp),colors=ButtonDefaults.buttonColors(containerColor=Electric)){Text("Send OTP",fontWeight=FontWeight.Black);Spacer(Modifier.width(8.dp));Icon(Icons.Default.ArrowForward,null)}
            Text("By continuing, you agree to our Terms & Privacy Policy",Modifier.fillMaxWidth().padding(top=18.dp),textAlign=TextAlign.Center,fontSize=11.sp,color=Color(0xFF9AA0AF))
        }}
    }
}

@Composable
fun OtpScreen(phone:String,error:Boolean,onVerify:(String)->Unit,onBack:()->Unit){
    var otp by remember{mutableStateOf("")};var seconds by remember{mutableIntStateOf(30)}
    LaunchedEffect(seconds){if(seconds>0){delay(1000);seconds--}}
    OnboardingFrame(Icons.Default.MarkEmailRead,"Check your messages","Enter the 4-digit code sent to +91 $phone.",onBack){
        OutlinedTextField(otp,{otp=it.filter(Char::isDigit).take(4)},Modifier.fillMaxWidth(),label={Text("One-time password")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.NumberPassword),singleLine=true,shape=RoundedCornerShape(18.dp),isError=error,textStyle=LocalTextStyle.current.copy(fontSize=25.sp,letterSpacing=12.sp,textAlign=TextAlign.Center))
        Button({onVerify(otp)},Modifier.fillMaxWidth().padding(top=18.dp).height(58.dp),enabled=otp.length==4,shape=RoundedCornerShape(18.dp),colors=ButtonDefaults.buttonColors(containerColor=Electric)){Text("Verify and continue",fontWeight=FontWeight.Black)}
        Text(if(seconds>0)"Resend code in 0:${seconds.toString().padStart(2,'0')}" else "Resend code",Modifier.fillMaxWidth().padding(top=20.dp).clickable(enabled=seconds==0){seconds=30},textAlign=TextAlign.Center,color=Electric,fontWeight=FontWeight.Bold)
        Text("Demo OTP: any 4 digits",Modifier.fillMaxWidth().padding(top=10.dp),textAlign=TextAlign.Center,fontSize=12.sp,color=Color.Gray)
    }
}
