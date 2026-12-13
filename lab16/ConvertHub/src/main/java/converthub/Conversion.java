package converthub;
public enum Conversion {
 TEMPERATURE("Celsius","Fahrenheit",1.8,32), WEIGHT("Pounds","Kilograms",0.45359237,0), LENGTH("Feet","Centimeters",30.48,0), DISTANCE("Miles","Kilometers",1.609344,0), VOLUME("US gallons","Liters",3.785411784,0);
 public final String from,to; private final double factor,offset;
 Conversion(String f,String t,double a,double b){from=f;to=t;factor=a;offset=b;}
 public double convert(String input,boolean reverse){if(input.length()>80)throw new IllegalArgumentException("Input too long"); double x=Double.parseDouble(input.trim()); if(!Double.isFinite(x)||Math.abs(x)>1e100)throw new IllegalArgumentException("Enter a finite number within range"); if(this!=TEMPERATURE&&x<0)throw new IllegalArgumentException("Enter a nonnegative measurement"); return reverse?(x-offset)/factor:x*factor+offset;}
}
