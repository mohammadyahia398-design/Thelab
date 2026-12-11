package com.marlin.codelibrary.interactions
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerType
import kotlin.test.*
class EditorInteractionsTest {
 @Test fun disabledModifierReturnsOriginal(){val m=Modifier; assertSame(m,m.editorInteractions(EditorInteractionCallbacks(),enabled=false))}
 @Test fun pointerSamplePreservesInputData(){val p=PointerSample(Offset(12f,18f),Offset(10f,16f),0.65f,PointerType.Touch); assertEquals(Offset(12f,18f),p.position); assertEquals(Offset(10f,16f),p.previousPosition); assertEquals(0.65f,p.pressure); assertEquals(PointerType.Touch,p.type)}
 @Test fun callbackContractCanRepresentDragLifecycle(){val e=mutableListOf<String>(); val c=EditorInteractionCallbacks(onTap={e.add("tap")},onDragStart={e.add("start")},onDrag={_,_->e.add("drag")},onDragEnd={e.add("end")},onDragCancel={e.add("cancel")}); c.onTap(Offset.Zero); c.onDragStart(Offset.Zero); c.onDrag(PointerSample(Offset.Zero,Offset.Zero,1f,PointerType.Stylus),Offset.Zero); c.onDragEnd(); c.onDragCancel(); assertEquals(listOf("tap","start","drag","end","cancel"),e)}
 @Test fun defaultCallbacksAreSafeNoOps(){val c=EditorInteractionCallbacks(); c.onTap(Offset.Zero); c.onDragStart(Offset.Zero); c.onDrag(PointerSample(Offset.Zero,Offset.Zero,0f,PointerType.Mouse),Offset.Zero); c.onDragEnd(); c.onDragCancel()}
}