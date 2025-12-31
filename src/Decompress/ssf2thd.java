package Decompress;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import Util.FileTools;

public class ssf2thd {
	public static String outname = "";
	public static byte[] decompress(ByteBuffer mb) throws Exception
	{
		mb.order(ByteOrder.BIG_ENDIAN);
		byte[] magic = new byte[8];
		mb.get(magic);
		String check = "SG28XT03";
		if(!new String(magic).equals(check))
		{
			throw(new Exception("Not a valid file."));
		}
		int unk01 = mb.getInt();
		int dataLength = mb.getInt();
		if(dataLength != mb.remaining())
		{
			throw(new Exception(String.format("Byte buffer of size %d does not match data length %d!",mb.remaining(),dataLength)));
		}
		int dataLength2 = mb.getInt();
		System.out.println(dataLength+", "+dataLength2);
		StringBuffer sb = new StringBuffer();
		char character=' ';
		while(true)
		{
			character = (char) mb.get();
			if(character == 0x00)
				break;
			sb.append(character);
		}
		outname = sb.toString();
		int unk02 = mb.getInt(); //Garbage value
		int filler = 4-(outname.length()+1)%4;
		while(filler != 4)
		{
			mb.get(new byte[filler]); //Fix to get proper values.
		}
		int dwWidth = mb.getChar();
		int dwHeight = mb.getChar();
		int unk03 = mb.getInt();
		int unk04 = mb.getInt();
		System.out.println(String.format("Unknown: %d, %d, %d, %d", unk01,unk02,unk03,unk04));
		byte[] rgba = new byte[4*dwHeight*dwWidth];
		byte[] data = new byte[dwHeight*dwWidth];
		mb.get(data);
		UnDDS.DecompressImage(rgba,dwWidth,dwHeight,data,0,4); //We are going to assume DXT3.
		return rgba;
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
		byte[] buffer = null;
		try{
			buffer = ssf2thd.decompress(FileTools.openFile(filename));
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		FileOutputStream fos = new FileOutputStream(outname+".raw");
		fos.write(buffer);
		fos.close();
	}
}
