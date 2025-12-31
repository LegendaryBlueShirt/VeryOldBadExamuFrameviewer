package Arcana;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.channels.FileChannel;
import java.nio.channels.FileChannel.MapMode;

import javax.imageio.ImageIO;

public class StageDump {
	public static void main(String args[])throws IOException {
		String pathname;
		if(args.length > 0)
		{
			pathname = args[0];
		}
		else
		{
			BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
			pathname = br.readLine();
		}
		
		for(int m = 0;m < 26;m++) {
			String filename = Loader.ArcanaFiles.values()[m].getFilename();
			String fullpath = pathname + filename;
			
			FileInputStream fis = new FileInputStream(new File(fullpath));
			FileChannel fc = fis.getChannel();
			AgiFile[] files = ArxFile.unArx(fc.map(MapMode.READ_ONLY, 0, fc.size()));
			File outfolder = new File("stage/"+filename.substring(0,3));
			outfolder.mkdirs();
			
			for(int n = 0;n < files.length;n++) {
				AgiFile a = files[n];
				ImageIO.write(a.getSprite(0,0,a.getWidth(),a.getHeight()), "png", new File("stage/"+filename.substring(0,3)+"/"+n+".png"));
			//TODO:
			}
		}
	}
}
