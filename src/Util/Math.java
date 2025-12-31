package Util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Math {
	//Adapted from
	//http://fpmurphy.blogspot.com/2008/12/half-precision-floating-point-format_14.html
	static float HalfToFloat(short input)
	{
	    int s = ((input >> 15) & 0x00000001);     // sign
	    int e = ((input >> 10) & 0x0000001f);     // exponent
	    int f = (input &         0x000003ff);     // fraction

	    if (e == 0)
	    {
	       if (f == 0)
	          return Float.intBitsToFloat(s << 31);
	       else
	       {
	          while ((f & 0x00000400) == 0)
	          {
	             f <<= 1;
	             e -= 1;
	          }
	          e += 1;
	          f &= ~0x00000400;
	       }
	    }
	    else if (e == 31)
	    {
	       if (f == 0)
	          return Float.intBitsToFloat((s << 31) | 0x7f800000);
	       else
	          return Float.intBitsToFloat((s << 31) | 0x7f800000 | (f << 13));
	    }

	    e = e + (127 -15);
	    f = f << 13;

	    return Float.intBitsToFloat((s << 31) | (e << 23) | f);
	}
	public static short getShort(int offset,byte[] buffer)
	{
		int v1 = buffer[offset]&0xff;
		int v2 = buffer[offset+1]&0xff;
		return (short) (v1 | (v2<<8));
	}
	public static void main(String args[])throws IOException
	{
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		System.out.println("Input a hex string.");
		String in = br.readLine();
		short input = (short) Integer.parseInt(in, 16);
		System.out.print(in+", "+input);
		float output = HalfToFloat(input);
		System.out.println(", "+output);
	}
}
