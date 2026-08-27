package com.routerunner.driver

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.routerunner.driver.domain.model.*
import com.routerunner.driver.presentation.*

@Composable fun LoginScreen(error:Boolean,onLogin:(String,String)->Unit){
 var id by remember{mutableStateOf("")};var pin by remember{mutableStateOf("")}
 val pulse by rememberInfiniteTransition(label="logo").animateFloat(1f,1.07f,infiniteRepeatable(tween(1100),RepeatMode.Reverse),label="pulse")
 Column(Modifier.fillMaxSize().background(Mist).padding(28.dp),verticalArrangement=Arrangement.Center){
  Box(Modifier.size((72*pulse).dp).shadow(20.dp,RoundedCornerShape(24.dp)).background(BrandBlue,RoundedCornerShape(24.dp)),contentAlignment=Alignment.Center){Icon(Icons.Default.Route,null,Modifier.size(38.dp),Color.White)}
  Spacer(Modifier.height(28.dp));Text("RouteRunner",fontSize=34.sp,fontWeight=FontWeight.Black);Text("Every stop. Smarter.",fontSize=17.sp,color=Color(0xFF667085));Spacer(Modifier.height(42.dp))
  OutlinedTextField(id,{id=it},Modifier.fillMaxWidth(),label={Text("Driver ID")},leadingIcon={Icon(Icons.Default.Badge,null)},shape=RoundedCornerShape(16.dp),singleLine=true);Spacer(Modifier.height(14.dp))
  OutlinedTextField(pin,{pin=it},Modifier.fillMaxWidth(),label={Text("Secure PIN")},leadingIcon={Icon(Icons.Default.Lock,null)},shape=RoundedCornerShape(16.dp),visualTransformation=PasswordVisualTransformation(),singleLine=true)
  AnimatedVisibility(error){Text("Check your driver ID and PIN.",color=MaterialTheme.colorScheme.error,modifier=Modifier.padding(top=10.dp))};Spacer(Modifier.height(24.dp))
  Button({onLogin(id,pin)},Modifier.fillMaxWidth().height(58.dp),shape=RoundedCornerShape(18.dp)){Text("Start my shift",fontWeight=FontWeight.Bold);Spacer(Modifier.width(10.dp));Icon(Icons.Default.ArrowForward,null)}
 }
}

@Composable fun DriverNavigation(vm:DriverViewModel,state:DriverUiState){val nav=rememberNavController();NavHost(nav,"route",enterTransition={fadeIn()+slideInHorizontally{it/6}},exitTransition={fadeOut()}){
 composable("route"){RouteScreen(state,{vm.selectStop(it);nav.navigate("stop/$it")},{nav.navigate("add")},{nav.navigate("load")},{vm.startRoute();nav.navigate("navigate")},{nav.navigate("history")})}
 composable("stop/{id}",arguments=listOf(navArgument("id"){type=NavType.IntType})){StopScreen(state,vm::scanNext,{vm.complete(DeliveryStatus.ATTEMPTED)},{nav.popBackStack()},{nav.navigate("proof")})}
 composable("proof"){ProofScreen(vm){nav.navigate("route"){popUpTo("route"){inclusive=true}}}}
 composable("add"){AddStopsScreen({nav.popBackStack()},vm::importManifest,vm::addManualStop)}
 composable("load"){VehicleLoadingScreen(state,vm::loadNextPackage){nav.popBackStack()}}
 composable("navigate"){ActiveNavigationScreen(state,{id->vm.selectStop(id);nav.navigate("stop/$id")}){nav.popBackStack()}}
 composable("history"){DeliveryHistoryScreen(state,vm::undoStop){nav.popBackStack()}}
}}

@Composable fun RouteScreen(state:DriverUiState,open:(Int)->Unit,add:()->Unit,load:()->Unit,navigate:()->Unit,history:()->Unit){var optimized by remember{mutableStateOf(false)};var expanded by remember{mutableStateOf(false)};val next=state.stops.firstOrNull{it.status==DeliveryStatus.PENDING}
 Box(Modifier.fillMaxSize().background(Mist)){Column{RouteHeader(state);RouteMap(state.stops,optimized,Modifier.fillMaxWidth().weight(.46f));Surface(Modifier.fillMaxWidth().weight(.54f),shape=RoundedCornerShape(topStart=30.dp,topEnd=30.dp),shadowElevation=18.dp){
  LazyColumn(contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
   item{Box(Modifier.width(42.dp).height(5.dp).clip(CircleShape).background(Color(0xFFD5DAE5)).align(Alignment.CenterHorizontally));RouteSummary(state)}
   item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){FilledTonalButton({optimized=true},Modifier.weight(1f).height(52.dp),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.filledTonalButtonColors(containerColor=Color(0xFFE9ECFF))){Icon(Icons.Default.AutoFixHigh,null);Spacer(Modifier.width(7.dp));Text(if(optimized)"Optimized" else "Optimize",fontWeight=FontWeight.Bold)};Button(navigate,Modifier.weight(1f).height(52.dp),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=BrandGreen)){Icon(Icons.Default.PlayArrow,null);Text(if(state.routeStarted)"Resume" else "Start route",fontWeight=FontWeight.Bold)}}}
   item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){RouteTool(Icons.Default.AddLocationAlt,"Add stops",add,Modifier.weight(1f));RouteTool(Icons.Default.Inventory,"Load",load,Modifier.weight(1f));RouteTool(Icons.Default.History,"History",history,Modifier.weight(1f))}}
   next?.let{item{Text("UP NEXT",color=BrandBlue,fontSize=12.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.2.sp);NextStop(it,open)}}
   item{Row(verticalAlignment=Alignment.CenterVertically){Text("All stops",Modifier.weight(1f),fontSize=19.sp,fontWeight=FontWeight.Bold);TextButton({expanded=!expanded}){Text(if(expanded)"Collapse" else "View all")}}}
   if(expanded)items(state.stops,key={it.id}){CompactStop(it,open)}
  }
 }}
 AnimatedVisibility(optimized,Modifier.align(Alignment.TopCenter).padding(top=90.dp),enter=slideInVertically{-it}+fadeIn()){Surface(shape=RoundedCornerShape(28.dp),color=Ink,shadowElevation=8.dp){Row(Modifier.padding(horizontal=17.dp,vertical=10.dp)){Icon(Icons.Default.Bolt,null,tint=Color(0xFFFFD166));Spacer(Modifier.width(7.dp));Text("Optimized · 18 min saved",color=Color.White,fontWeight=FontWeight.Bold)}}}
 }}

@Composable private fun RouteTool(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,onClick:()->Unit,modifier:Modifier){Surface(modifier.clickable(onClick=onClick),shape=RoundedCornerShape(14.dp),color=Mist){Column(Modifier.padding(vertical=11.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(icon,null,tint=BrandBlue);Text(label,fontSize=11.sp,fontWeight=FontWeight.Bold)}}}

@Composable private fun RouteHeader(state:DriverUiState){val pending=state.stops.count{it.status==DeliveryStatus.PENDING};Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal=18.dp,vertical=11.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Good morning, Nipun",fontSize=13.sp,color=Color(0xFF667085));Text("Today’s route",fontSize=25.sp,fontWeight=FontWeight.Black)};Surface(shape=CircleShape,color=Color.White,shadowElevation=5.dp){BadgedBox({Badge(containerColor=WarmOrange){Text("$pending")}}){Icon(Icons.Default.LocalShipping,null,Modifier.padding(13.dp),BrandBlue)}}}}

@Composable private fun RouteMap(stops:List<DeliveryStop>,optimized:Boolean,modifier:Modifier){val progress by animateFloatAsState(if(optimized)1f else .22f,tween(1200),label="route");val pts=listOf(Offset(.13f,.76f),Offset(.28f,.57f),Offset(.43f,.65f),Offset(.55f,.42f),Offset(.72f,.31f),Offset(.84f,.16f));Box(modifier.background(Color(0xFFE8EEF2))){
 Canvas(Modifier.fillMaxSize()){repeat(7){i->drawLine(Color.White.copy(.9f),Offset(0f,size.height*(i+1)/8),Offset(size.width,size.height*(i+1)/8+if(i%2==0)30f else -22f),8f)};repeat(5){i->drawLine(Color.White.copy(.85f),Offset(size.width*(i+1)/6,0f),Offset(size.width*(i+1)/6+22f,size.height),7f)};val path=Path();pts.forEachIndexed{i,p->val o=Offset(p.x*size.width,p.y*size.height);if(i==0)path.moveTo(o.x,o.y)else path.lineTo(o.x,o.y)};drawPath(path,Color.White,style=Stroke(16f,cap=StrokeCap.Round));drawPath(path,BrandBlue.copy(alpha=.25f+.75f*progress),style=Stroke(8f,cap=StrokeCap.Round))}
 pts.take(stops.size).forEachIndexed{i,p->MapPin(i+1,stops[i].status,Modifier.align(Alignment.TopStart).offset((p.x*360).dp-19.dp,(p.y*230).dp-19.dp))}
 Surface(Modifier.align(Alignment.BottomStart).padding(15.dp),shape=RoundedCornerShape(14.dp),color=Color.White,shadowElevation=6.dp){Row(Modifier.padding(11.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.NearMe,null,tint=BrandBlue);Spacer(Modifier.width(7.dp));Column{Text("28.4 km",fontWeight=FontWeight.Black);Text("1 hr 42 min",fontSize=11.sp,color=Color.Gray)}}}
 Column(Modifier.align(Alignment.CenterEnd).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){MapButton(Icons.Default.MyLocation);MapButton(Icons.Default.Layers)}
 }}
@Composable private fun MapPin(n:Int,status:DeliveryStatus,m:Modifier){Surface(m.size(38.dp),shape=CircleShape,color=if(status==DeliveryStatus.PENDING)BrandBlue else BrandGreen,border=BorderStroke(4.dp,Color.White),shadowElevation=7.dp){Box(contentAlignment=Alignment.Center){if(status==DeliveryStatus.PENDING)Text("$n",color=Color.White,fontWeight=FontWeight.Black)else Icon(Icons.Default.Check,null,Modifier.size(17.dp),Color.White)}}}
@Composable private fun MapButton(icon:androidx.compose.ui.graphics.vector.ImageVector){Surface(shape=CircleShape,color=Color.White,shadowElevation=5.dp){Icon(icon,null,Modifier.padding(11.dp),Ink)}}
@Composable private fun RouteSummary(state:DriverUiState){val done=state.stops.count{it.status!=DeliveryStatus.PENDING};Row(Modifier.fillMaxWidth().padding(vertical=13.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("$done of ${state.stops.size} completed",fontSize=20.sp,fontWeight=FontWeight.Black);Text("${state.stops.size-done} stops · ${state.stops.sumOf{it.packages.size}} packages",color=Color.Gray)};CircularProgressIndicator({if(state.stops.isEmpty())0f else done.toFloat()/state.stops.size},Modifier.size(44.dp),color=BrandGreen,trackColor=Color(0xFFE8EBF2))}}
@Composable private fun NextStop(s:DeliveryStop,open:(Int)->Unit){Card(onClick={open(s.id)},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=Ink)){Row(Modifier.padding(17.dp),verticalAlignment=Alignment.CenterVertically){Surface(shape=RoundedCornerShape(13.dp),color=BrandBlue){Text("${s.id}",Modifier.padding(horizontal=14.dp,vertical=11.dp),color=Color.White,fontWeight=FontWeight.Black)};Column(Modifier.padding(horizontal=13.dp).weight(1f)){Text(s.customer,color=Color.White,fontWeight=FontWeight.Bold);Text(s.address,color=Color.White.copy(.65f),maxLines=1,overflow=TextOverflow.Ellipsis,fontSize=12.sp);Text("${s.packages.size} packages · ${s.window}",color=Color(0xFFA8B1FF),fontSize=11.sp)};Surface(shape=CircleShape,color=BrandGreen){Icon(Icons.Default.Navigation,null,Modifier.padding(10.dp),Color.White)}}}}
@Composable private fun CompactStop(s:DeliveryStop,open:(Int)->Unit){Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable{open(s.id)}.background(if(s.status==DeliveryStatus.PENDING)Mist else Color(0xFFE9F8F1)).padding(13.dp),verticalAlignment=Alignment.CenterVertically){MapPin(s.id,s.status,Modifier);Column(Modifier.padding(start=12.dp).weight(1f)){Text(s.customer,fontWeight=FontWeight.Bold);Text(s.address,fontSize=12.sp,color=Color.Gray,maxLines=1,overflow=TextOverflow.Ellipsis)};Icon(Icons.Default.ChevronRight,null,tint=Color.Gray)}}

@OptIn(ExperimentalMaterial3Api::class) @Composable fun StopScreen(state:DriverUiState,scan:()->Unit,issue:()->Unit,back:()->Unit,proof:()->Unit){val s=state.selectedStop?:return;val ctx=LocalContext.current;val ready=state.scannedPackages.size==s.packages.size;Scaffold(containerColor=Mist,topBar={TopAppBar({Text("Stop ${s.id} of ${state.stops.size}",fontWeight=FontWeight.Bold)},navigationIcon={IconButton(back){Icon(Icons.AutoMirrored.Filled.ArrowBack,null)}},colors=TopAppBarDefaults.topAppBarColors(containerColor=Mist))}){p->LazyColumn(Modifier.padding(p),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
 item{Card(shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=Ink)){Column(Modifier.padding(21.dp)){Row{Surface(shape=CircleShape,color=BrandBlue){Text("${s.id}",Modifier.padding(13.dp),Color.White,fontWeight=FontWeight.Black)};Column(Modifier.padding(start=13.dp)){Text(s.customer,color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Black);Text(s.address,color=Color.White.copy(.7f))}};Spacer(Modifier.height(17.dp));Button({ctx.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("geo:0,0?q=${Uri.encode(s.address)}")))},Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=BrandGreen),shape=RoundedCornerShape(15.dp)){Icon(Icons.Default.Navigation,null);Spacer(Modifier.width(8.dp));Text("Navigate to stop")}}}}
 if(s.instructions.isNotBlank())item{Card(colors=CardDefaults.cardColors(containerColor=Color(0xFFFFF2E9)),shape=RoundedCornerShape(16.dp)){Row(Modifier.padding(16.dp)){Icon(Icons.Default.Info,null,tint=WarmOrange);Text(s.instructions,Modifier.padding(start=10.dp),fontWeight=FontWeight.Medium)}}}
 item{Row{Text("Scan packages",Modifier.weight(1f),fontSize=19.sp,fontWeight=FontWeight.Black);Text("${state.scannedPackages.size}/${s.packages.size}",color=BrandBlue,fontWeight=FontWeight.Bold)}}
 items(s.packages){pkg->val ok=pkg in state.scannedPackages;Card(colors=CardDefaults.cardColors(containerColor=if(ok)Color(0xFFE9F8F1)else Color.White),shape=RoundedCornerShape(16.dp)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Icon(if(ok)Icons.Default.CheckCircle else Icons.Default.Inventory2,null,tint=if(ok)BrandGreen else Color.Gray);Text(pkg,Modifier.padding(start=12.dp).weight(1f),fontWeight=FontWeight.Bold);Text(if(ok)"Ready" else "Pending",color=if(ok)BrandGreen else Color.Gray)}}}
 item{OutlinedButton(scan,Modifier.fillMaxWidth().height(54.dp),enabled=!ready,shape=RoundedCornerShape(16.dp)){Icon(Icons.Default.QrCodeScanner,null);Spacer(Modifier.width(8.dp));Text(if(ready)"All packages scanned" else "Scan next package")};Spacer(Modifier.height(8.dp));Button(proof,Modifier.fillMaxWidth().height(56.dp),enabled=ready,shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=BrandGreen)){Text("Complete delivery",fontWeight=FontWeight.Bold)};TextButton({issue();back()},Modifier.fillMaxWidth()){Text("Skip / report issue",color=WarmOrange)}}
 }}}

@OptIn(ExperimentalMaterial3Api::class) @Composable fun ProofScreen(vm:DriverViewModel,finish:()->Unit){var name by remember{mutableStateOf("")};var notes by remember{mutableStateOf("")};var photo by remember{mutableStateOf(false)};Scaffold(containerColor=Mist,topBar={TopAppBar({Text("Proof of delivery",fontWeight=FontWeight.Bold)},colors=TopAppBarDefaults.topAppBarColors(containerColor=Mist))}){p->Column(Modifier.padding(p).padding(20.dp).fillMaxSize(),verticalArrangement=Arrangement.spacedBy(15.dp)){Surface(Modifier.align(Alignment.CenterHorizontally).size(78.dp),shape=CircleShape,color=Color(0xFFE3F7ED)){Icon(Icons.Default.Verified,null,Modifier.padding(20.dp),BrandGreen)};Text("Almost there",Modifier.align(Alignment.CenterHorizontally),fontSize=25.sp,fontWeight=FontWeight.Black);Text("Add a quick proof for a secure handoff.",Modifier.align(Alignment.CenterHorizontally),color=Color.Gray);OutlinedTextField(name,{name=it},Modifier.fillMaxWidth(),label={Text("Received by")},leadingIcon={Icon(Icons.Default.Person,null)},shape=RoundedCornerShape(16.dp));OutlinedTextField(notes,{notes=it},Modifier.fillMaxWidth(),label={Text("Driver notes (optional)")},minLines=3,shape=RoundedCornerShape(16.dp));Card(Modifier.fillMaxWidth().height(130.dp).clickable{photo=true},colors=CardDefaults.cardColors(containerColor=if(photo)Color(0xFFE9F8F1)else Color.White),shape=RoundedCornerShape(20.dp),border=BorderStroke(1.dp,if(photo)BrandGreen else Color(0xFFDDE2EE))){Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){Icon(if(photo)Icons.Default.CheckCircle else Icons.Default.AddAPhoto,null,Modifier.size(36.dp),if(photo)BrandGreen else BrandBlue);Text(if(photo)"Delivery photo added" else "Tap to add delivery photo",fontWeight=FontWeight.Bold)}}};Spacer(Modifier.weight(1f));Button({vm.complete(DeliveryStatus.DELIVERED);finish()},Modifier.fillMaxWidth().height(58.dp),enabled=name.isNotBlank()&&photo,shape=RoundedCornerShape(18.dp),colors=ButtonDefaults.buttonColors(containerColor=BrandGreen)){Icon(Icons.Default.Check,null);Spacer(Modifier.width(8.dp));Text("Confirm delivery",fontWeight=FontWeight.Bold)}}}}
