package moi3.performance;

import java.io.InputStream;
import java.nio.file.*;
import java.util.Properties;
import static moi3.performance.ShiftRpmSettings.*;

public class DisplayRedlineTest {
    static void check(ThemeStyle style,int rpm){
        select(REDLINE,(rpm-3000)/50);
        assert displayRedline(1)==rpm;
        assert option(REDLINE,selected(REDLINE)).equals(rpm+" rpm");
        VectorDial dial=new VectorDial(style,"engine_speed",272.2f,true,false,0,1);
        VectorDial.Shape band=dial.face.get(dial.face.size()-1);
        assert band.argb==0xFFFF332A;
        double angle=Math.toRadians(135+270.0*rpm/VehicleReadings.RPM_MAX);
        assert Math.abs(band.pts[0]-117*Math.cos(angle))<0.001;
        assert Math.abs(band.pts[1]-117*Math.sin(angle))<0.001;
    }

    public static void main(String[] args)throws Exception{
        ThemeStyle style=ThemeStyle.parse(new String(Files.readAllBytes(Paths.get(args[0])),"UTF-8"));
        Path file=Paths.get(System.getProperty("moi3.shiftlight.settings.file"));
        Files.write(file,"yellowRpm=4000\nshiftCueRpm=4400\ndisplayRedlineRpm=9900\n".getBytes("UTF-8"));
        assert displayRedline(1)==6500;
        Calibration warnings=calibration();
        assert warnings.yellowRpm==4000 && warnings.redRpm==4400;
        check(style,4500);
        check(style,7000);
        check(style,7950);
        select(REDLINE,count(REDLINE));
        assert displayRedline(1)==7950 && calibration()==warnings;
        select(REDLINE,adjacent(REDLINE,-1));
        assert displayRedline(1)==7900;
        select(YELLOW,3901);
        Properties saved=new Properties();
        try(InputStream in=Files.newInputStream(file)){saved.load(in);}
        assert "7900".equals(saved.getProperty("displayRedlineRpm"));
        assert "3900".equals(saved.getProperty("yellowRpm"));
        assert "4400".equals(saved.getProperty("shiftCueRpm"));
        assert reset() && displayRedline(1)==6500;
    }
}
