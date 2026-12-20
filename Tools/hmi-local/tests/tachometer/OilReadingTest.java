package moi3.performance;

import java.util.HashMap;
import java.util.Map;

public class OilReadingTest {
    static Map<String,String> feed(String raw,String unit){
        Map<String,String> data=new HashMap<>();
        data.put("schema","1");data.put("origin","HMI");
        data.put("oil.count","1");data.put("oil.valid","true");data.put("oil.supported","true");
        data.put("oil.state","VALID");data.put("oil.raw",raw);data.put("oil.unit",unit);
        return data;
    }

    public static void main(String[] args){
        assert VehicleReadings.oilWarmup(feed("-15","C"))==0;
        assert VehicleReadings.oilWarmup(feed("40","enum:0"))==0;
        assert VehicleReadings.oilWarmup(feed("60.5","C"))==0.5;
        assert VehicleReadings.oilWarmup(feed("140","F"))==0.5;
        assert VehicleReadings.oilWarmup(feed("176","enum:1"))==1;
        assert VehicleReadings.oilWarmup(feed("105","C"))==1;
        assert VehicleReadings.oilWarmup(feed("30","?"))==1;
        for(String invalid:new String[]{"--","NaN","-273","Infinity",""})
            assert VehicleReadings.oilWarmup(feed(invalid,"C"))==1;
        for(String field:new String[]{"schema","origin","oil.count","oil.supported","oil.valid","oil.unit","oil.raw","oil.state"}){
            Map<String,String> data=feed("30","C");
            data.remove(field);
            assert VehicleReadings.oilWarmup(data)==1:field;
        }
        Map<String,String> data=feed("30","C");
        for(String state:new String[]{"STALE","LAST KNOWN","WAITING","UNSUPPORTED"}){
            data.put("oil.state",state);
            assert VehicleReadings.oilWarmup(data)==1;
        }
        data.clear();
        data.put("origin","HMI");data.put("schema","1");
        data.put("rpm.count","1");data.put("rpm.valid","true");data.put("rpm.supported","true");
        data.put("rpm.state","VALID");data.put("rpm.raw","4000");data.put("rpm.unit","rpm");
        assert VehicleReadings.oilWarmup(data)==1;
        assert VehicleReadings.dial(data,VehicleReadings.ENGINE_SPEED).fraction==500;
    }
}
