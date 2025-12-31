package Decompress;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import Util.FileTools;

public class Unpk3 {
	
	public static byte[] decompress(ByteBuffer mb)
	{
		//Since we can't dynamically allocate a byte array we'll do two passes over the data.
		//the first pass will simply determine the size of our output buffer.
		//2014 LBS to the rescue, fuck that noise ^
		
		mb.order(ByteOrder.LITTLE_ENDIAN);
		int position= 0;
		char[] copyBuffer = new char[0x1000];
		ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
		int loop,control,offset;
		char code;
		/*mb.mark();
		while(mb.remaining() > 0)
		{
			control = mb.getChar();
			for(int n =15;n >=0;n--)
			{
				if(mb.remaining() == 0)
					break;
				code = mb.getChar();
				if((control & 0x8000) == 0)
				{
					buffersize+=2;
				}
				else
				{
					loop = ((code&0xf000)>>12) + 2;
					buffersize += (loop*2);
				}
				control = control<<1;
			}
		}
		// Pass #2
		outputbuffer = new byte[buffersize];
		mb.reset();*/
		while(mb.remaining() > 0)
		{
			control = mb.getChar();
			for(int n =15;n >=0;n--)
			{
				if(mb.remaining() == 0)
					break;
				code = mb.getChar();
				//mb.get(code);
				
				if((control & 0x8000) == 0)
				{
					outputBuffer.write((byte)(code&0xff));
					outputBuffer.write((byte)(code>>>8));
					copyBuffer[(position++)%copyBuffer.length] = code;
				}
				else
				{
					loop = code>>>12;
					loop+=2;
					offset = position - ((code & 0xfff) + 1);
					
					for(int m = 0;m < loop;m++)
					{
						outputBuffer.write((byte)(copyBuffer[offset%copyBuffer.length]&0xff));
						outputBuffer.write((byte)(copyBuffer[offset%copyBuffer.length]>>>8));
						copyBuffer[(position++)%copyBuffer.length] = copyBuffer[(offset++)%copyBuffer.length];
					}
				}
				control = control<<1;
			}
		}
		return outputBuffer.toByteArray();
	}
	
	public static void main(String[] args)throws IOException
	{
		String filename;
		if(args.length > 0)
		{
			filename = args[0];
		}
		else
		{
			BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
			filename = br.readLine();
		}
		byte[] buffer = Unpk3.decompress(FileTools.openFile(filename));
		FileOutputStream fos = new FileOutputStream("output.raw");
		fos.write(buffer);
		fos.close();
	}
}
