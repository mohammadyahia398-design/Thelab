package com.marlin.codelibrary.rendering
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import com.marlin.codelibrary.geometry.Rect2
import com.marlin.codelibrary.geometry.Vec2
import kotlin.test.*
class VectorRendererModelTest {
 @Test fun sceneRetainsDeclaredOrder(){val s=VectorScene(listOf(VectorObject("back",VectorGeometry.Rectangle(Rect2(0f,0f,10f,10f))),VectorObject("front",VectorGeometry.Ellipse(Rect2(2f,2f,8f,8f))))); assertEquals(listOf("back","front"),s.objects.map{it.id})}
 @Test fun objectIdentityAndOpacityAreValidated(){assertFailsWith<IllegalArgumentException>{VectorObject(" ",VectorGeometry.Rectangle(Rect2(0f,0f,1f,1f)))}; assertFailsWith<IllegalArgumentException>{VectorObject("x",VectorGeometry.Rectangle(Rect2(0f,0f,1f,1f)),opacity=Float.NaN)}; assertFailsWith<IllegalArgumentException>{VectorObject("x",VectorGeometry.Rectangle(Rect2(0f,0f,1f,1f)),opacity=1.1f)}}
 @Test fun invisibleObjectsRemainInSceneModel(){val o=VectorObject("hidden",VectorGeometry.Rectangle(Rect2(0f,0f,2f,2f)),isVisible=false); val s=VectorScene(listOf(o)); assertEquals(1,s.objects.size); assertFalse(s.objects.single().isVisible)}
 @Test fun rectangleRadiusAndStrokeWidthAreValidated(){assertFailsWith<IllegalArgumentException>{VectorGeometry.Rectangle(Rect2(0f,0f,1f,1f),Float.NaN)}; assertFailsWith<IllegalArgumentException>{VectorStroke(Color.Black,0f)}; assertFailsWith<IllegalArgumentException>{VectorStroke(Color.Black,Float.POSITIVE_INFINITY)}}
 @Test fun polygonPointMinimumDependsOnClosure(){assertFailsWith<IllegalArgumentException>{VectorGeometry.Polygon(listOf(Vec2(0f,0f),Vec2(1f,1f)),true)}; assertFailsWith<IllegalArgumentException>{VectorGeometry.Polygon(listOf(Vec2(0f,0f)),false)}; assertEquals(2,VectorGeometry.Polygon(listOf(Vec2(0f,0f),Vec2(1f,1f)),false).points.size)}
 @Test fun strokeCapAndJoinArePreserved(){val s=VectorStroke(Color.Red,3f,StrokeCap.Butt,StrokeJoin.Bevel); assertEquals(StrokeCap.Butt,s.cap); assertEquals(StrokeJoin.Bevel,s.join)}
 @Test fun visibleFilteringDoesNotMutateScene(){val s=VectorScene(listOf(VectorObject("a",VectorGeometry.Ellipse(Rect2(0f,0f,1f,1f))),VectorObject("b",VectorGeometry.Ellipse(Rect2(0f,0f,1f,1f)),isVisible=false))); assertEquals(listOf("a"),s.objects.filter{it.isVisible}.map{it.id}); assertEquals(2,s.objects.size)}
}