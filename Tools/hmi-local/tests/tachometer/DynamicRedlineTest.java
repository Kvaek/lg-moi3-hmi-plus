package moi3.performance;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;

public class DynamicRedlineTest {
    static void check(ThemeStyle style,double warmth,double expected){
        VectorDial dial=new VectorDial(style,"engine_speed",272.2f,true,false,0,warmth);
        VectorDial.Shape red=dial.face.get(dial.face.size()-1);
        assert red.argb==0xFFFF332A;
        double angle=Math.toRadians(135+270.0*expected/VehicleReadings.RPM_MAX);
        assert Math.abs(red.pts[0]-117*Math.cos(angle))<0.001;
        assert Math.abs(red.pts[1]-117*Math.sin(angle))<0.001;
        assert Math.abs(red.pts[red.pts.length-1]-117*Math.sin(Math.toRadians(405)))<0.001;
    }

    public static void main(String[] args)throws Exception{
        ThemeStyle style=ThemeStyle.parse(new String(Files.readAllBytes(Paths.get(args[0])),"UTF-8"));
        int previous=0;
        for(int temp=20;temp<=100;temp++){
            double warmth=VehicleReadings.oilWarmup(OilReadingTest.feed(""+temp,"C"));
            int rpm=VehicleReadings.displayRedline(warmth);
            assert rpm>=previous&&rpm>=3000&&rpm<=6500;
            if(temp<=40)assert rpm==3000;
            if(temp>40&&temp<=80)assert rpm>previous;
            if(temp==60)assert rpm==4750;
            if(temp>=80)assert rpm==6500;
            previous=rpm;
            check(style,warmth,3000+87.5*Math.max(0,Math.min(40,temp-40)));
        }
        check(style,VehicleReadings.oilWarmup(Collections.emptyMap()),6500);
        check(style,VehicleReadings.oilWarmup(OilReadingTest.feed("104","F")),3000);
        assert VehicleReadings.redlineStart(0.25,0)==0.25;
        assert VehicleReadings.redlineStart(1,0)==1;
        assert VehicleReadings.redlineStart(0.75,1)==0.75;
        VectorDial other=new VectorDial(style,"voltage",244,false,false,0,0);
        for(VectorDial.Shape shape:other.face)assert shape.argb!=0xFFFF332A;
    }
}
