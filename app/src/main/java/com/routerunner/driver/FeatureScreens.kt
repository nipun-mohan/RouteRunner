package com.routerunner.driver

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.routerunner.driver.domain.model.DeliveryStatus
import com.routerunner.driver.domain.model.StopType
import com.routerunner.driver.presentation.DriverUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AddStopsScreen(back:()->Unit,importManifest:()->Unit,addManual:(String,String,Boolean)->Unit){
 var scanDone by remember{mutableStateOf(false)};var manual by remember{mutableStateOf(false)};var name by remember{mutableStateOf("")};var address by remember{mutableStateOf("")};var pickup by remember{mutableStateOf(false)}
 Scaffold(containerColor=Mist,topBar={TopAppBar({Text("Add stops",fontWeight=FontWeight.Bold)},navigationIcon={IconButton(back){Icon(Icons.AutoMirrored.Filled.ArrowBack,null)}},colors=TopAppBarDefaults.topAppBarColors(containerColor=Mist))}){p->LazyColumn(Modifier.padding(p),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  item{Text("Build your route",fontSize=27.sp,fontWeight=FontWeight.Black);Text("Import a whole manifest or add stops one at a time.",color=Color.Gray)}
  item{FeatureCard(Icons.Default.DocumentScanner,"Scan manifest","Point the camera at a printed route sheet") {scanDone=true}}
  item{FeatureCard(Icons.Default.UploadFile,"Import CSV / photo","Automatically detect addresses and packages") {scanDone=true}}
  item{FeatureCard(Icons.Default.Mic,"Speak addresses","Hands-free stop entry for drivers") {scanDone=true}}
  item{AnimatedVisibility(scanDone){Card(colors=CardDefaults.cardColors(containerColor=Color(0xFFE9F8F1)),shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(18.dp)){Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.CheckCircle,null,tint=BrandGreen);Text("  Manifest recognized",fontWeight=FontWeight.Black)};Text("2 stops · 3 packages found",color=Color.Gray);Spacer(Modifier.height(12.dp));Button({importManifest();back()},Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=BrandGreen)){Text("Add to route")}}}}}
  item{OutlinedButton({manual=!manual},Modifier.fillMaxWidth(),shape=RoundedCornerShape(16.dp)){Icon(Icons.Default.AddLocationAlt,null);Text("  Add address manually")}}
  item{AnimatedVisibility(manual){Column(verticalArrangement=Arrangement.spacedBy(10.dp)){OutlinedTextField(name,{name=it},Modifier.fillMaxWidth(),label={Text("Customer or business")},shape=RoundedCornerShape(15.dp));OutlinedTextField(address,{address=it},Modifier.fillMaxWidth(),label={Text("Full address")},shape=RoundedCornerShape(15.dp));Row(verticalAlignment=Alignment.CenterVertically){Switch(pickup,{pickup=it});Text("  Pickup stop")};Button({addManual(name,address,pickup);back()},Modifier.fillMaxWidth(),enabled=name.isNotBlank()&&address.isNotBlank()){Text("Add stop")}}}}
 }}}

@Composable private fun FeatureCard(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,subtitle:String,onClick:()->Unit){Card(onClick=onClick,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(19.dp)){Row(Modifier.padding(17.dp),verticalAlignment=Alignment.CenterVertically){Surface(shape=RoundedCornerShape(14.dp),color=Color(0xFFE9ECFF)){Icon(icon,null,Modifier.padding(12.dp),BrandBlue)};Column(Modifier.padding(start=13.dp).weight(1f)){Text(title,fontWeight=FontWeight.Black);Text(subtitle,fontSize=12.sp,color=Color.Gray)};Icon(Icons.Default.ChevronRight,null,tint=Color.Gray)}}}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun VehicleLoadingScreen(state:DriverUiState,loadNext:()->Unit,back:()->Unit){val packages=state.stops.flatMap{stop->stop.packages.map{stop to it}};val complete=state.loadedPackages.size==packages.size
 Scaffold(containerColor=Mist,topBar={TopAppBar({Text("Load vehicle",fontWeight=FontWeight.Bold)},navigationIcon={IconButton(back){Icon(Icons.AutoMirrored.Filled.ArrowBack,null)}},colors=TopAppBarDefaults.topAppBarColors(containerColor=Mist))}){p->Column(Modifier.padding(p).padding(18.dp).fillMaxSize()){
  Text("Load in reverse stop order",fontSize=25.sp,fontWeight=FontWeight.Black);Text("Last delivery goes in first, so every parcel stays reachable.",color=Color.Gray);Spacer(Modifier.height(16.dp));LinearProgressIndicator({if(packages.isEmpty())0f else state.loadedPackages.size.toFloat()/packages.size},Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),color=BrandGreen);Text("${state.loadedPackages.size} of ${packages.size} loaded",Modifier.padding(vertical=10.dp),fontWeight=FontWeight.Bold)
  LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(9.dp)){items(packages.reversed(),key={it.second}){(stop,pkg)->val loaded=pkg in state.loadedPackages;Card(colors=CardDefaults.cardColors(containerColor=if(loaded)Color(0xFFE9F8F1)else Color.White),shape=RoundedCornerShape(16.dp)){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){Surface(shape=CircleShape,color=if(loaded)BrandGreen else BrandBlue){Text("${stop.id}",Modifier.padding(10.dp),Color.White,fontWeight=FontWeight.Black)};Column(Modifier.padding(start=12.dp).weight(1f)){Text(pkg,fontWeight=FontWeight.Bold);Text("${stop.customer} · ${stop.type.name.lowercase()}",fontSize=12.sp,color=Color.Gray)};Icon(if(loaded)Icons.Default.CheckCircle else Icons.Default.QrCodeScanner,null,tint=if(loaded)BrandGreen else BrandBlue)}}}}
  Button(if(complete)back else loadNext,Modifier.fillMaxWidth().height(56.dp),shape=RoundedCornerShape(17.dp),colors=ButtonDefaults.buttonColors(containerColor=if(complete)BrandGreen else BrandBlue)){Icon(if(complete)Icons.Default.Check else Icons.Default.QrCodeScanner,null);Text(if(complete)"  Loading complete" else "  Scan next parcel",fontWeight=FontWeight.Bold)}
 }}}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun ActiveNavigationScreen(state:DriverUiState,openStop:(Int)->Unit,back:()->Unit){val next=state.stops.firstOrNull{it.status==DeliveryStatus.PENDING};var instruction by remember{mutableStateOf(0)};val directions=listOf("Turn left onto 12th Main","Continue straight for 600 m","Destination is on your right")
 Scaffold(containerColor=Color(0xFFE8EEF2),topBar={TopAppBar({Text("Active route",fontWeight=FontWeight.Bold)},navigationIcon={IconButton(back){Icon(Icons.AutoMirrored.Filled.ArrowBack,null)}},colors=TopAppBarDefaults.topAppBarColors(containerColor=Color.Transparent))}){p->Box(Modifier.padding(p).fillMaxSize()){
  RouteMapBackdrop()
  Card(Modifier.align(Alignment.TopCenter).padding(18.dp).fillMaxWidth().animateContentSize(),colors=CardDefaults.cardColors(containerColor=BrandBlue),shape=RoundedCornerShape(22.dp)){Row(Modifier.padding(18.dp),verticalAlignment=Alignment.CenterVertically){Icon(if(instruction==0)Icons.Default.TurnLeft else Icons.Default.Straight,null,Modifier.size(38.dp),Color.White);Column(Modifier.padding(start=14.dp).weight(1f)){Text(if(instruction==0)"40 m" else "${600-instruction*250} m",color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Black);Text(directions[instruction],color=Color.White)};IconButton({instruction=(instruction+1)%directions.size}){Icon(Icons.Default.SkipNext,null,tint=Color.White)}}}
  next?.let{Card(Modifier.align(Alignment.BottomCenter).padding(18.dp).fillMaxWidth(),shape=RoundedCornerShape(26.dp),elevation=CardDefaults.cardElevation(defaultElevation=16.dp)){Column(Modifier.padding(20.dp)){Row{Surface(shape=CircleShape,color=BrandBlue){Text("${it.id}",Modifier.padding(12.dp),Color.White,fontWeight=FontWeight.Black)};Column(Modifier.padding(start=12.dp).weight(1f)){Text(it.customer,fontSize=19.sp,fontWeight=FontWeight.Black);Text(it.address,color=Color.Gray)}};Spacer(Modifier.height(14.dp));Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){OutlinedButton({instruction=(instruction+1)%directions.size},Modifier.weight(1f)){Text("Skip")};Button({openStop(it.id)},Modifier.weight(2f),colors=ButtonDefaults.buttonColors(containerColor=BrandGreen)){Text("I’ve arrived",fontWeight=FontWeight.Bold)}}}}}
 }}}
@Composable private fun RouteMapBackdrop(){Box(Modifier.fillMaxSize().background(Color(0xFFDDE7E9))){repeat(6){i->Box(Modifier.offset(x=(i*67).dp,y=(100+i*45).dp).width(240.dp).height(8.dp).background(Color.White).rotate(if(i%2==0)20f else -12f))};Icon(Icons.Default.Navigation,null,Modifier.align(Alignment.Center).size(54.dp),BrandBlue)}}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun DeliveryHistoryScreen(state:DriverUiState,undo:(Int)->Unit,back:()->Unit){val done=state.stops.filter{it.status!=DeliveryStatus.PENDING};Scaffold(containerColor=Mist,topBar={TopAppBar({Text("Route activity",fontWeight=FontWeight.Bold)},navigationIcon={IconButton(back){Icon(Icons.AutoMirrored.Filled.ArrowBack,null)}},colors=TopAppBarDefaults.topAppBarColors(containerColor=Mist))}){p->LazyColumn(Modifier.padding(p),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){item{Text("Delivery history",fontSize=26.sp,fontWeight=FontWeight.Black);Text("Review proof, attempts, and undo mistakes.",color=Color.Gray)};if(done.isEmpty())item{Box(Modifier.fillParentMaxSize(.7f),contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){Icon(Icons.Default.History,null,Modifier.size(52.dp),Color.LightGray);Text("No completed stops yet",color=Color.Gray)}}}else items(done,key={it.id}){s->Card(shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(16.dp)){Row{Icon(if(s.status==DeliveryStatus.DELIVERED)Icons.Default.Verified else Icons.Default.Report,null,tint=if(s.status==DeliveryStatus.DELIVERED)BrandGreen else WarmOrange);Column(Modifier.padding(start=11.dp).weight(1f)){Text(s.customer,fontWeight=FontWeight.Black);Text(s.address,fontSize=12.sp,color=Color.Gray);Text(if(s.status==DeliveryStatus.DELIVERED)"Delivered · proof recorded" else "Delivery attempted",fontSize=12.sp,color=if(s.status==DeliveryStatus.DELIVERED)BrandGreen else WarmOrange)};TextButton({undo(s.id)}){Text("Undo")}}}}}}}}
