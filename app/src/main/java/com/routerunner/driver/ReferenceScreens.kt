package com.routerunner.driver

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.routerunner.driver.domain.model.DeliveryStop
import com.routerunner.driver.domain.model.StopType
import com.routerunner.driver.presentation.DriverUiState
import com.routerunner.driver.presentation.DriverViewModel

private val RefBlue = Color(0xFF3E59D9)
private val RefGreen = Color(0xFF4AAF59)
private val RefOrange = Color(0xFFF47B2A)
private val RefBg = Color(0xFFF7F8FA)
private val RefSoft = Color(0xFFF4F6F9)

@Composable
private fun ReferenceRouteScreen(
    state: DriverUiState,
    open: (Int) -> Unit,
    add: () -> Unit,
    load: () -> Unit,
    navigate: () -> Unit,
    history: () -> Unit,
) {
    var selectedId by remember(state.stops) { mutableStateOf(state.stops.firstOrNull()?.id) }
    Column(Modifier.fillMaxSize().background(RefBg)) {
        ReferenceRouteHeader(load, add, history)
        Box(Modifier.fillMaxWidth().height(285.dp)) {
            ReferenceMap(state.stops)
            Column(Modifier.align(Alignment.CenterEnd).padding(18.dp)) {
                MapControl(Icons.Default.MyLocation)
                MapControl(Icons.Default.Add)
                MapControl(Icons.Default.Remove)
            }
        }
        Surface(
            Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
            shadowElevation = 14.dp,
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { Box(Modifier.width(48.dp).height(5.dp).clip(CircleShape).background(Color(0xFFCCD0D8)).align(Alignment.CenterHorizontally)) }
                items(state.stops, key = { it.id }) { stop ->
                    ReferenceStopCard(
                        stop = stop,
                        expanded = selectedId == stop.id,
                        onExpand = { selectedId = if (selectedId == stop.id) null else stop.id },
                        onNavigate = navigate,
                        onComplete = { open(stop.id) },
                        onSkip = { selectedId = state.stops.firstOrNull { it.id > stop.id }?.id },
                    )
                }
            }
        }
    }
}

@Composable
private fun ReferenceRouteHeader(load: () -> Unit, add: () -> Unit, history: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.ArrowBack, null, Modifier.size(29.dp))
        Column(Modifier.padding(start = 22.dp).weight(1f)) {
            Text("Sample: Delhi run", fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text("27 Aug 2026", color = Color(0xFF737986), fontSize = 15.sp)
        }
        IconButton(load) { Icon(Icons.Default.DeliveryDining, "Load vehicle", Modifier.size(28.dp)) }
        IconButton(add) { Icon(Icons.Default.Search, "Add or search stops", Modifier.size(28.dp)) }
        IconButton(history) { Icon(Icons.Default.MoreVert, "Route actions", Modifier.size(28.dp)) }
    }
}

@Composable
private fun ReferenceMap(stops: List<DeliveryStop>) {
    Box(Modifier.fillMaxSize().background(Color(0xFFE7ECEA))) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            repeat(7) { i ->
                drawLine(Color.White, androidx.compose.ui.geometry.Offset(0f, size.height * (i + 1) / 8), androidx.compose.ui.geometry.Offset(size.width, size.height * (i + 1) / 8 + (i % 3 - 1) * 45), 9f)
            }
            repeat(5) { i ->
                drawLine(Color(0xFFCBD6DE), androidx.compose.ui.geometry.Offset(size.width * (i + 1) / 6, 0f), androidx.compose.ui.geometry.Offset(size.width * (i + 1) / 6 + 60f, size.height), 4f)
            }
            val route = androidx.compose.ui.graphics.Path().apply { moveTo(size.width*.45f,size.height*.94f);lineTo(size.width*.5f,size.height*.65f);lineTo(size.width*.62f,size.height*.52f);lineTo(size.width*.57f,size.height*.28f) }
            drawPath(route, RefBlue, style = androidx.compose.ui.graphics.drawscope.Stroke(10f))
        }
        Text("Delhi\nदिल्ली", Modifier.align(Alignment.Center), fontSize = 31.sp, lineHeight = 34.sp, fontWeight = FontWeight.Black)
        val offsets = listOf(0.46f to .71f, .56f to .59f, .63f to .48f, .58f to .35f, .52f to .25f)
        stops.take(5).forEachIndexed { index, stop ->
            val point = offsets[index]
            Surface(
                Modifier.align(Alignment.TopStart).offset((point.first * 360).dp, (point.second * 260).dp).size(38.dp),
                shape = CircleShape,
                color = RefBlue,
                border = BorderStroke(3.dp, Color.White),
                shadowElevation = 5.dp,
            ) { Box(contentAlignment = Alignment.Center) { Text("${stop.id}", color = Color.White, fontWeight = FontWeight.Black) } }
        }
    }
}

@Composable private fun MapControl(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(shape = if (icon == Icons.Default.MyLocation) CircleShape else RoundedCornerShape(0.dp), color = Color.White, shadowElevation = 3.dp) {
        Icon(icon, null, Modifier.padding(13.dp).size(25.dp), tint = if (icon == Icons.Default.MyLocation) RefBlue else Color(0xFF20242B))
    }
}

@Composable
private fun ReferenceStopCard(stop: DeliveryStop, expanded: Boolean, onExpand: () -> Unit, onNavigate: () -> Unit, onComplete: () -> Unit, onSkip: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE1E3E8)),
    ) {
        Column(Modifier.clickable(onClick = onExpand).padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Surface(shape = CircleShape, color = RefBlue) { Box(Modifier.size(54.dp), contentAlignment = Alignment.Center) { Text("${stop.id}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black) } }
                Column(Modifier.padding(start = 14.dp).weight(1f)) {
                    Text(if (expanded) stop.address else stop.customer, fontSize = 18.sp, fontWeight = FontWeight.Black, maxLines = if(expanded) 2 else 1, overflow = TextOverflow.Ellipsis)
                    Text(if (expanded) stop.customer else stop.address, color = Color(0xFF777D89), fontSize = 14.sp, maxLines = 2)
                    if (!expanded) {
                        Spacer(Modifier.height(10.dp)); StopTypeSelector(stop.type)
                        Row(Modifier.padding(top = 9.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Schedule, null, Modifier.size(18.dp), tint = Color.Gray); Text("  ETA: ${etaFor(stop.id)}", fontWeight = FontWeight.Bold) }
                    }
                }
                if (expanded) Surface(shape = CircleShape, color = RefBlue) { Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) { Text("${stop.id}", color = Color.White, fontWeight = FontWeight.Black) } } else Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.Gray)
            }
            AnimatedVisibility(expanded) {
                Column {
                    Card(Modifier.fillMaxWidth().padding(top = 16.dp), colors = CardDefaults.cardColors(containerColor = RefSoft), shape = RoundedCornerShape(15.dp)) {
                        Column(Modifier.padding(15.dp)) {
                            Row { Metric(Icons.Default.CalendarMonth,"ETA","08:${10+stop.id} AM",Modifier.weight(1f)); Metric(Icons.Default.Schedule,"Current ETA",etaFor(stop.id),Modifier.weight(1f)) }
                            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color(0xFFE5E7EB))
                            Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Timer,null,Modifier.size(18.dp),Color.Gray);Text("  ${10+stop.id}m",fontWeight=FontWeight.Bold);Spacer(Modifier.width(20.dp));Icon(Icons.Default.Straighten,null,Modifier.size(18.dp),Color.Gray);Text("  4.3 km",fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));Text("More Info  ›",color=RefBlue,fontWeight=FontWeight.Bold) }
                        }
                    }
                    Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Button(onNavigate, Modifier.weight(1.35f).height(54.dp), colors=ButtonDefaults.buttonColors(containerColor=if(stop.id==1)RefBlue else RefOrange), shape=RoundedCornerShape(14.dp)) { Icon(if(stop.id==1)Icons.Default.Navigation else Icons.Default.Bolt,null);Text(if(stop.id==1)"  Navigate" else "  Go here next",fontWeight=FontWeight.Bold) }
                        Button(onComplete, Modifier.weight(1.35f).height(54.dp), colors=ButtonDefaults.buttonColors(containerColor=RefGreen), shape=RoundedCornerShape(14.dp)) { Text("Complete",fontWeight=FontWeight.Bold) }
                        OutlinedButton(onSkip, Modifier.weight(.72f).height(54.dp), shape=RoundedCornerShape(14.dp)) { Text("Skip",color=Color(0xFF5E6470),fontWeight=FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable private fun StopTypeSelector(type: StopType) { Row(Modifier.clip(RoundedCornerShape(9.dp)).background(Color(0xFFF1F2F5)).padding(2.dp)) { Surface(shape=RoundedCornerShape(7.dp),color=if(type==StopType.DELIVERY)Color(0xFF356BE0) else Color.Transparent){Text("🚚 Delivery",Modifier.padding(horizontal=10.dp,vertical=6.dp),color=if(type==StopType.DELIVERY)Color.White else Color.Gray,fontSize=12.sp,fontWeight=FontWeight.Bold)};Text("▣ Pickup",Modifier.padding(horizontal=10.dp,vertical=6.dp),color=Color.Gray,fontSize=12.sp) } }
@Composable private fun Metric(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,value:String,modifier:Modifier){Column(modifier){Row(verticalAlignment=Alignment.CenterVertically){Icon(icon,null,Modifier.size(18.dp),Color.Gray);Text("  $label",color=Color.Gray)};Text(value,Modifier.padding(top=6.dp),fontWeight=FontWeight.Black,fontSize=17.sp)}}
private fun etaFor(id:Int)=when(id){1->"03:35 PM";2->"03:52 PM";else->"04:${(id*8).toString().padStart(2,'0')} PM"}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProofScreen(vm: DriverViewModel, finish: () -> Unit) {
    val state by vm.uiState.collectAsState(); val stop = state.selectedStop
    var delivered by remember { mutableStateOf(true) }
    var reason by remember { mutableStateOf<String?>(null) }
    var signature by remember { mutableStateOf(false) }
    var photo by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }
    val readyCount = 1 + listOf(reason != null, signature, photo).count { it }
    val canConfirm = reason != null && signature && photo
    Scaffold(
        containerColor = RefBg,
        topBar = { TopAppBar({ Text("Proof of Delivery", fontSize=24.sp,fontWeight=FontWeight.Black) }, navigationIcon={IconButton(finish){Icon(Icons.Default.ArrowBack,null)}}, colors=TopAppBarDefaults.topAppBarColors(containerColor=RefBg)) },
        bottomBar = {
            Surface(shadowElevation=12.dp,color=Color.White){Column(Modifier.navigationBarsPadding().padding(16.dp)){Row(verticalAlignment=Alignment.CenterVertically){Surface(shape=CircleShape,color=Color(0xFFEAF8EF)){Icon(Icons.Default.MyLocation,null,Modifier.padding(11.dp),RefGreen)};Column(Modifier.padding(start=12.dp)){Text(if(canConfirm)"Ready to save proof" else "Required: delivery reason and proof",fontWeight=FontWeight.Black);Text("GPS location is attached automatically when this stop is saved.",fontSize=12.sp,color=Color.Gray)}};Spacer(Modifier.height(12.dp));Button({vm.complete(if(delivered)DeliveryStatus.DELIVERED else DeliveryStatus.ATTEMPTED);finish()},Modifier.fillMaxWidth().height(58.dp),enabled=canConfirm,shape=RoundedCornerShape(18.dp),colors=ButtonDefaults.buttonColors(containerColor=RefGreen)){Icon(Icons.Default.CheckCircle,null);Text("  Confirm ${if(delivered)"Delivery" else "Attempt"}",fontSize=17.sp,fontWeight=FontWeight.Black)}}}
        }
    ){p->LazyColumn(Modifier.padding(p),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
        item { stop?.let { ProofHero(it) } }
        item { ProofChecklist(readyCount, reason!=null, signature, photo) }
        item { OutcomeCard(delivered){delivered=it;reason=null} }
        item { ReasonCard(delivered,reason){reason=it} }
        item { ProofAssetCard("Customer Signature","Capture a doorstep signature when the recipient signs for the stop.","Add signature","Open pad",Icons.Default.Draw,Color(0xFFEAF3FF),RefBlue,signature){signature=true} }
        item { ProofAssetCard("Photos","Add drop-off or failed-attempt photos to support this stop event.","Add photo","Camera or gallery",Icons.Default.AddAPhoto,Color(0xFFECF9F0),RefGreen,photo){photo=true} }
        item { Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=Color.White),border=BorderStroke(1.dp,Color(0xFFE1E3E8))){Column(Modifier.padding(18.dp)){Text("Driver Notes",fontSize=20.sp,fontWeight=FontWeight.Black);Text("Leave context that dispatch or support may need later.",color=Color.Gray);OutlinedTextField(notes,{notes=it},Modifier.fillMaxWidth().padding(top=14.dp),placeholder={Text("Package left with concierge, customer requested side gate delivery, no answer at door…")},minLines=4,shape=RoundedCornerShape(15.dp))}} }
    }}
}

@Composable private fun ProofHero(stop:DeliveryStop){Card(colors=CardDefaults.cardColors(containerColor=RefGreen),shape=RoundedCornerShape(25.dp)){Column(Modifier.padding(20.dp)){Row{Text("⚙  Delivered flow",Modifier.clip(CircleShape).background(Color.White.copy(.12f)).padding(horizontal=13.dp,vertical=8.dp),color=Color.White,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));Surface(shape=RoundedCornerShape(17.dp),color=Color.White.copy(.12f)){Text("${stop.id}",Modifier.padding(16.dp),Color.White,fontSize=26.sp,fontWeight=FontWeight.Black)}};Text(stop.address,Modifier.padding(top=18.dp),Color.White,fontSize=25.sp,lineHeight=29.sp,fontWeight=FontWeight.Black);Row(Modifier.padding(top=18.dp).fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Color.White.copy(.1f)).padding(15.dp),verticalAlignment=Alignment.CenterVertically){Surface(shape=RoundedCornerShape(13.dp),color=Color.White.copy(.12f)){Text(stop.customer.take(2).uppercase(),Modifier.padding(13.dp),Color.White,fontWeight=FontWeight.Black)};Column(Modifier.padding(start=13.dp)){Text(stop.customer,color=Color.White,fontWeight=FontWeight.Black);Text("No contact number provided",color=Color.White.copy(.72f))}};Row(Modifier.padding(top=13.dp)){Text("◷  5 min stop",Modifier.clip(CircleShape).background(Color.White.copy(.12f)).padding(10.dp),Color.White);Spacer(Modifier.width(10.dp));Text("▣  ${stop.type.name.lowercase().replaceFirstChar{it.uppercase()}}",Modifier.clip(CircleShape).background(Color.White.copy(.12f)).padding(10.dp),Color.White)}}}}
@Composable private fun ProofChecklist(count:Int,reason:Boolean,signature:Boolean,photo:Boolean){Card(shape=RoundedCornerShape(20.dp),border=BorderStroke(1.dp,Color(0xFFE1E3E8))){Column(Modifier.padding(18.dp)){Row{Column(Modifier.weight(1f)){Text("Proof Checklist",fontSize=20.sp,fontWeight=FontWeight.Black);Text("Capture the final proof details before closing this stop.",color=Color.Gray)};Text("$count/4\nready",fontWeight=FontWeight.Black)};LinearProgressIndicator({count/4f},Modifier.fillMaxWidth().padding(top=14.dp).height(7.dp).clip(CircleShape),color=RefGreen);Row(Modifier.padding(top=14.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){ChecklistChip("Reason",reason,Modifier.weight(1f));ChecklistChip("Signature",signature,Modifier.weight(1f));ChecklistChip("Photo",photo,Modifier.weight(1f))}}}}
@Composable private fun ChecklistChip(label:String,ready:Boolean,modifier:Modifier){Surface(modifier,shape=RoundedCornerShape(14.dp),color=if(ready)Color(0xFFEAF8EF)else Color(0xFFF7EAEA),border=BorderStroke(1.dp,if(ready)RefGreen.copy(.35f)else Color(0xFFEABFC0))){Column(Modifier.padding(12.dp)){Icon(if(ready)Icons.Default.CheckCircle else Icons.Default.Pending,null,tint=if(ready)RefGreen else Color(0xFFD23B3E));Text(label,fontSize=12.sp,fontWeight=FontWeight.Bold);Text(if(ready)"Ready" else "Required",fontSize=11.sp,color=if(ready)RefGreen else Color(0xFFD23B3E))}}}
@Composable private fun OutcomeCard(delivered:Boolean,onSelect:(Boolean)->Unit){Card(shape=RoundedCornerShape(20.dp),border=BorderStroke(1.dp,Color(0xFFE1E3E8))){Column(Modifier.padding(18.dp)){Text("Delivery Outcome",fontSize=20.sp,fontWeight=FontWeight.Black);Text("Choose what happened at the stop before saving this proof.",color=Color.Gray);Row(Modifier.padding(top=14.dp),horizontalArrangement=Arrangement.spacedBy(10.dp)){OutcomeOption("Delivered",delivered,RefGreen,{onSelect(true)},Modifier.weight(1f));OutcomeOption("Missed",!delivered,Color(0xFF667085),{onSelect(false)},Modifier.weight(1f))}}}}
@Composable private fun OutcomeOption(label:String,selected:Boolean,color:Color,onClick:()->Unit,modifier:Modifier){Surface(modifier.clickable(onClick=onClick),shape=RoundedCornerShape(16.dp),color=if(selected)color.copy(.12f)else RefSoft,border=BorderStroke(if(selected)2.dp else 1.dp,if(selected)color else Color(0xFFE1E3E8))){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Icon(if(selected)Icons.Default.CheckCircle else Icons.Default.Cancel,null,tint=if(selected)color else Color.LightGray);Text("  $label",fontWeight=FontWeight.Black,color=if(selected)color else Ink)}}}
@Composable private fun ReasonCard(delivered:Boolean,selected:String?,onSelect:(String)->Unit){val reasons=if(delivered)listOf("Delivered to Recipient","Left at Front Door","Left at Concierge","Left in Mailbox","Other")else listOf("Customer unavailable","Unsafe location","Address not found","Customer refused","Other");Card(shape=RoundedCornerShape(20.dp),border=BorderStroke(1.dp,Color(0xFFE1E3E8))){Column(Modifier.padding(18.dp)){Row{Column(Modifier.weight(1f)){Text("Reason",fontSize=20.sp,fontWeight=FontWeight.Black);Text("Pick the reason that best matches the stop outcome.",color=Color.Gray)};Text("Required",Modifier.clip(CircleShape).background(RefSoft).padding(10.dp),color=Color.Gray,fontWeight=FontWeight.Bold)};reasons.forEach{reason->Surface(Modifier.fillMaxWidth().padding(top=11.dp).clickable{onSelect(reason)},shape=RoundedCornerShape(15.dp),color=RefSoft,border=BorderStroke(1.dp,if(selected==reason)RefGreen else Color(0xFFE1E3E8))){Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){RadioButton(selected==reason,{onSelect(reason)});Text(reason,Modifier.padding(start=8.dp),fontSize=16.sp)}}}}}}
@Composable private fun ProofAssetCard(title:String,subtitle:String,action:String,hint:String,icon:androidx.compose.ui.graphics.vector.ImageVector,bg:Color,color:Color,ready:Boolean,onClick:()->Unit){Card(shape=RoundedCornerShape(20.dp),border=BorderStroke(1.dp,Color(0xFFE1E3E8))){Column(Modifier.padding(18.dp)){Row{Column(Modifier.weight(1f)){Text(title,fontSize=20.sp,fontWeight=FontWeight.Black);Text(subtitle,color=Color.Gray)};Text(if(ready)"1 / 1" else "0 / 1",Modifier.clip(CircleShape).background(RefSoft).padding(10.dp),fontWeight=FontWeight.Bold)};Surface(Modifier.padding(top=16.dp).width(220.dp).clickable(onClick=onClick),shape=RoundedCornerShape(18.dp),color=bg,border=BorderStroke(1.dp,color.copy(.35f))){Column(Modifier.padding(20.dp)){Icon(if(ready)Icons.Default.CheckCircle else icon,null,Modifier.size(30.dp),color);Text(if(ready)"Added" else action,Modifier.padding(top=14.dp),fontSize=18.sp,fontWeight=FontWeight.Black);Text(if(ready)"Tap to replace" else hint,color=color)}}}}}
