package converthub;
import java.nio.file.*;import java.util.*;
public class SelfTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args)throws Exception{for(Conversion c:Conversion.values()){double x=c.convert("25",false);check(Math.abs(c.convert(Double.toString(x),true)-25)<1e-9);}check(Conversion.TEMPERATURE.convert("0",false)==32);try{Conversion.WEIGHT.convert("NaN",false);throw new AssertionError();}catch(IllegalArgumentException expected){} Path p=Files.createTempDirectory("converthub-test");try{Store s=new Store(p);s.register("alice","long-password-123".toCharArray());check(s.login("alice","long-password-123".toCharArray()));check(!s.login("alice","wrong".toCharArray()));s.save("alice",List.of("test conversion"));check(s.read("alice").equals(List.of("test conversion")));check(s.read("bob").isEmpty());try{s.read("../escape");throw new AssertionError();}catch(IllegalArgumentException expected){} }finally{try(var paths=Files.walk(p)){for(Path f:paths.sorted(Comparator.reverseOrder()).toList())Files.delete(f);}}System.out.println("All self-tests passed");}
}
