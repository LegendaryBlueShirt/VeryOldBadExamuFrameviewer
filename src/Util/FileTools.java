package Util;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileChannel.MapMode;

public class FileTools {
	public static MappedByteBuffer openFile(String f)
	{
		File file = new File(f);
		return openFile(file);
	}
	public static MappedByteBuffer openFile(File f)
	{
		RandomAccessFile raf = null;
		//FileInputStream fis=null;
		MappedByteBuffer mb=null;
		try{
			raf = new RandomAccessFile(f,"r");
			//fis = new FileInputStream(f);
		}
		catch(FileNotFoundException e)
		{
			System.err.println(String.format("File not found %s",f.getName()));
			return null;
		}
		FileChannel fc = raf.getChannel();
		try{
			mb = fc.map(MapMode.READ_ONLY, 0, fc.size());
		}
		catch(IOException e)
		{
			System.err.println("Error mapping file to memory.");
			return null;
		}
		mb.order(ByteOrder.LITTLE_ENDIAN);
		try {
			fc.close();
		} catch (IOException e) {
			System.err.println("Could not close file.");
			return null;
		}
		return mb;
	}
}
