package com.routerunner.driver

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.routerunner.driver.domain.model.DeliveryStatus
import com.routerunner.driver.presentation.DriverUiState

private val DashNavy=Color(0xFF0D1734)
private val DashIndigo=Color(0xFF5168F5)
private val DashMint=Color(0xFF39C7AC)
private val DashBg=Color(0xFFF4F6FB)

@Composable
fun DashboardScreen(state:DriverUiState,openRoute:()->Unit,openHistory:()->Unit){
    val done=state.stops.count{it.status!=DeliveryStatus.PENDING};val next=state.stops.firstOrNull{it.status==DeliveryStatus.PENDING}
    val dashboardTitle=when(state.language){"हिन्दी"->"ड्राइवर डैशबोर्ड";"ಕನ್ನಡ"->"ಚಾಲಕ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್";"தமிழ்"->"ஓட்டுநர் முகப்பு";"Français"->"Tableau de bord";"Español"->"Panel del conductor";else->"Command center"}
    LazyColumn(Modifier.fillMaxSize().background(DashBg).statusBarsPadding(),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(20.dp)){
        item{Row(verticalAlignment=Alignment.CenterVertically){Surface(shape=RoundedCornerShape(16.dp),color=Color.White,shadowElevation=2.dp){Icon(Icons.Default.GridView,null,Modifier.padding(13.dp),DashNavy)};Column(Modifier.padding(start=13.dp).weight(1f)){Text(dashboardTitle,fontSize=25.sp,fontWeight=FontWeight.Black,color=DashNavy,maxLines=1);Text(state.language+" · 27 August",fontSize=13.sp,color=Color.Gray)};Surface(shape=CircleShape,color=Color.White,shadowElevation=2.dp){Icon(Icons.Default.NotificationsNone,null,Modifier.padding(13.dp),DashNavy)}}}
        item{Card(onClick=openRoute,shape=RoundedCornerShape(26.dp),colors=CardDefaults.cardColors(containerColor=DashNavy)){Column(Modifier.padding(22.dp)){Row(verticalAlignment=Alignment.CenterVertically){Text("LIVE ROUTE",Modifier.clip(CircleShape).background(DashMint.copy(.18f)).padding(horizontal=12.dp,vertical=7.dp),color=DashMint,fontSize=11.sp,fontWeight=FontWeight.Black);Spacer(Modifier.weight(1f));Text("$done/${state.stops.size}",color=Color.White,fontWeight=FontWeight.Black)};Text("Bengaluru Central Run",Modifier.padding(top=18.dp),fontSize=25.sp,fontWeight=FontWeight.Black,color=Color.White);LinearProgressIndicator({if(state.stops.isEmpty())0f else done.toFloat()/state.stops.size},Modifier.fillMaxWidth().padding(top=13.dp).height(7.dp).clip(CircleShape),color=DashMint,trackColor=Color.White.copy(.12f));next?.let{Surface(Modifier.fillMaxWidth().padding(top=18.dp),shape=RoundedCornerShape(18.dp),color=Color.White.copy(.08f)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Surface(shape=CircleShape,color=DashIndigo){Text("${it.id}",Modifier.padding(11.dp),Color.White,fontWeight=FontWeight.Black)};Column(Modifier.padding(start=12.dp).weight(1f)){Text("UP NEXT",fontSize=10.sp,color=DashMint,fontWeight=FontWeight.Black);Text(it.customer,color=Color.White,fontWeight=FontWeight.Bold);Text(it.address,color=Color.White.copy(.6f),fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)};Icon(Icons.Default.ArrowForward,null,tint=Color.White)}}};Button(openRoute,Modifier.fillMaxWidth().padding(top=16.dp).height(54.dp),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=DashIndigo)){Icon(Icons.Default.Navigation,null);Text("  ${if(state.routeStarted)"Resume route" else "Start route"}",fontWeight=FontWeight.Black)}}}}
        item{Text("At a glance",fontSize=21.sp,fontWeight=FontWeight.Black,color=DashNavy);LazyRow(Modifier.padding(top=12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)){item{Insight("${state.stops.size-done}","Stops left",Icons.Default.LocationOn,DashIndigo)};item{Insight("28 km","Distance",Icons.Default.Route,DashMint)};item{Insight("1h 42m","Est. finish",Icons.Default.Schedule,Color(0xFFFF9F43))}}}
        item{Text("Today’s flow",fontSize=21.sp,fontWeight=FontWeight.Black,color=DashNavy);TimelineCard(state,openRoute)}
        item{Text("Shortcuts",fontSize=21.sp,fontWeight=FontWeight.Black,color=DashNavy);Row(Modifier.padding(top=12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)){Shortcut("Route map",Icons.Default.Map,openRoute,Modifier.weight(1f));Shortcut("Activity",Icons.Default.History,openHistory,Modifier.weight(1f));Shortcut("Support",Icons.Default.SupportAgent,{},Modifier.weight(1f))}}
    }
}
@Composable private fun Insight(value:String,label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,color:Color){Surface(Modifier.width(148.dp),shape=RoundedCornerShape(20.dp),color=Color.White){Column(Modifier.padding(17.dp)){Surface(shape=RoundedCornerShape(12.dp),color=color.copy(.1f)){Icon(icon,null,Modifier.padding(10.dp),color)};Text(value,Modifier.padding(top=14.dp),fontSize=23.sp,fontWeight=FontWeight.Black,color=DashNavy);Text(label,fontSize=12.sp,color=Color.Gray)}}}
@Composable
private fun TimelineCard(state: DriverUiState, onClick: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val visibleStops = state.stops.take(if (expanded) state.stops.size else 3)
    Card(
        Modifier.fillMaxWidth().padding(top = 12.dp).animateContentSize(),
        shape = RoundedCornerShape(22.dp),
    ) {
        Column(Modifier.padding(18.dp)) {
            visibleStops.forEachIndexed { index, stop ->
                Row(
                    Modifier.clickable(onClick = onClick).padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            Modifier.size(24.dp),
                            shape = CircleShape,
                            color = if (index == 0) DashIndigo else Color.White,
                            border = androidx.compose.foundation.BorderStroke(2.dp, if (index == 0) DashIndigo else Color.LightGray),
                        ) {}
                        if (index < visibleStops.lastIndex) Box(Modifier.width(2.dp).height(28.dp).background(Color(0xFFE2E5EC)))
                    }
                    Column(Modifier.padding(start = 12.dp).weight(1f)) {
                        Text("Stop ${stop.id} · ${stop.window.substringBefore('–')}", fontSize = 11.sp, color = Color.Gray)
                        Text(stop.customer, fontWeight = FontWeight.Bold)
                        Text(stop.address, fontSize = 12.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (index == 0) Text("NEXT", Modifier.clip(CircleShape).background(DashIndigo.copy(.1f)).padding(8.dp), color = DashIndigo, fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
            }
            TextButton({ expanded = !expanded }, Modifier.align(Alignment.CenterHorizontally)) {
                Text(if (expanded) "Show less" else "Show all ${state.stops.size} stops")
            }
        }
    }
}
@Composable private fun Shortcut(label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,onClick:()->Unit,modifier:Modifier){Surface(modifier.clickable(onClick=onClick),shape=RoundedCornerShape(18.dp),color=Color.White){Column(Modifier.padding(vertical=18.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(icon,null,tint=DashIndigo);Text(label,Modifier.padding(top=8.dp),fontSize=12.sp,fontWeight=FontWeight.Bold,color=DashNavy)}}}
