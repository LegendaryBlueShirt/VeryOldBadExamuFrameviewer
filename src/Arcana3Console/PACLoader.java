package Arcana3Console;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.channels.FileChannel.MapMode;
import java.util.ArrayList;


public class PACLoader {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	ArrayList<PacFile> files;
	FileChannel fc;
	int fileStart=0;
	
	PACLoader(File f) throws IOException
	{
		this.fileStart = 0;
		FileInputStream fis = new FileInputStream(f);
		fc = fis.getChannel();
		ByteBuffer openedFile = fc.map(MapMode.READ_ONLY, fileStart, fc.size());
		load(openedFile);
	}
	PACLoader(FileChannel fc, int fileStart, int fileSize) throws IOException
	{
		this.fileStart = fileStart;
		this.fc = fc;
		ByteBuffer openedFile = fc.map(MapMode.READ_ONLY, fileStart, fileSize);
		load(openedFile);
	}
	PACLoader getSubFileByName(String name)
	{
		for(PacFile p: files)
			if(p.name.equals(name))
				if(p.hasChild())
					return p.getChild();
		return null;
	}
	public ByteBuffer getData(int index)
	{
		return getData(files.get(index));
	}
	int getNumFiles()
	{
		return files.size();
	}
	ByteBuffer getData(PacFile p)
	{
		try {
			return fc.map(MapMode.READ_ONLY, p.offset, p.size);
		} catch (IOException e) {
			System.err.println("Failed to map data from "+p.name);
			e.printStackTrace();
		}
		return null;
	}
	void load(ByteBuffer mb) throws IOException
	{
		byte[] signature = new byte[4];
		mb.get(signature);
		String sigcheck = new String(signature);
		if(!sigcheck.equals("FPAC"))
		{
			throw new IOException("Bad file signature.");
		}
		files = new ArrayList<PacFile>();
		int startOffset = mb.getInt();
		int size = mb.getInt();
		if(size != mb.limit())
		{
			mb.order(ByteOrder.LITTLE_ENDIAN);
			mb.position(4);
			startOffset = mb.getInt();
			size = mb.getInt();
		}
		int nfiles = mb.getInt();
		int unk02 = mb.getInt();
		int nsize = mb.getInt();
		mb.get(new byte[8]); //Filler
		byte[] filename = new byte[nsize];
		byte[] filler = new byte[16-((nsize+12)%16)];
		if(filler.length == 16)
		{
			filler = new byte[0];
		}
		for(int n = 0;n < nfiles;n++)
		{
			mb.get(filename);
			String name = new String(filename).trim();
			int filenum = mb.getInt();
			int offset = mb.getInt()+startOffset+fileStart;
			int fileSize = mb.getInt();
			PacFile file = new PacFile(name,filenum,offset,fileSize);
			files.add(file);
			mb.get(filler);
			System.out.println("Loaded "+name);
			String test = name.substring(name.length()-4,name.length());
			if(test.toLowerCase().equals(".pac"))
			{
				System.out.println("Loading subarchive "+name);
				file.setChild(new PACLoader(fc,offset,fileSize));
			}
		}
		System.out.println("Number of file - "+files.size());
	}
	
	class PacFile
	{
		PACLoader child = null;
		String name;
		int filenum,offset,size;
		PacFile(String name,int filenum,int offset,int size)
		{
			this.name = name;
			this.filenum = filenum;
			this.offset = offset;
			this.size = size;
		}
		public void setChild(PACLoader p)
		{
			child = p;
		}
		public boolean hasChild()
		{
			return child!=null;
		}
		public PACLoader getChild()
		{
			return child;
		}
		public String toString()
		{
			return name;
		}
	}
	public static void main(String args[])throws IOException
	{
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		System.out.println("Load a pac file -");
		String path = br.readLine();
		File f = new File(path);
		new PACLoader(f);
	}
}

