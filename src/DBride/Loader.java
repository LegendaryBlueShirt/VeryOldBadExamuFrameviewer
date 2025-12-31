package DBride;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.util.ArrayList;

import javax.swing.JFileChooser;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;

import Arcana.ActFile;
import Decompress.Unpk3;
import GUI.FrameViewer;
import Generic.Animation;
import Generic.Character;
import Generic.Loadable;
import Util.FileTools;

public class Loader extends Loadable implements ActionListener{
	static Loader assets;
	JMenu boxes;
	final static String SEPARATOR = System.getProperty("file.separator");
	public enum Characters implements Character {
		KUON	("Kuon Sumeragi",0,7,2,3),
		ASUMA	("Asuma Shidou",1,7,2,8),
		SOUYA	("Souya Tachibana",2,10,1,3),
		NOAH	("Noah Tobari",3,4,1,12,1),
		NINA	("Nina Sumeragi",4,8,2,6),
		YUI	("Yui Emelia Mitsukihara",5,6,1,6),
		LICHT	("Licht Wulfstan Schwarz",6,8,2,8),
		REIZEI	("Reizei Abane",7,9,2,9),
		DUSK	("Dusk",8,10,2,7,1),
		PEKOMARU	("Pekomaru",9,12,1,3,2),
		DAWN	("Dawn",10,17,2,5),
		SHIFFON	("Shiffon",11,16,3,2),
		KUREHA	("Kureha Yamisaka",12,9,1,4),
		EVE	("Eve",13,7,1,7),
		BOSS	("Boss",14,6,4,6),
		JUDGEMENT	("Judgement Day",15,12,1,7),
		REBELION	("Rebellion",22,8,2,10,1);

		Loader assets = Loader.getInstance();
	    private int num,sprites1=-1,sprites2=-1,sprites3=-1,sprites4=-1;
	    private String name;
	    boolean hasExtra = true;
	    Characters(String name,int num,int s1,int s2,int s3) {
	        this.num = num;
	        this.sprites1 = s1;
	        this.sprites2 = s2;
	        this.sprites3 = s3;
	        this.name = name;
	        hasExtra = false;
	    }
	    Characters(String name,int num,int s1,int s2,int s3,int s4) {
	        this.num = num;
	        this.sprites1 = s1;
	        this.sprites2 = s2;
	        this.sprites3 = s3;
	        this.sprites4 = s4;
	        this.name = name;
	        hasExtra = false;
	    }
	    public boolean hasExtra()
	    {
	    	return hasExtra;
	    }
		public ByteBuffer getSpriteFile() {
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			byte[] output = null;
			try{
			for(int n = 0;n < sprites1;n++)
			{
				String filename = String.format("%schara%schara_%02d_%02d.pk3", 
						root,SEPARATOR,num,n);
				if(!(new File(filename).exists()))
				{
					filename = String.format("%schara_%02d_%02d.pk3",root,num,n);
				}
				if(!(new File(filename).exists()))
				{
					return null;
				}
				baos.write(Unpk3.decompress(FileTools.openFile(filename)));
			}
			output = baos.toByteArray();
			baos.close();
			}
			catch(IOException e)
			{
				e.printStackTrace();
			}
			return ByteBuffer.wrap(output);
		}
		public ByteBuffer getSpriteFile2() {
			if(sprites2 == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			byte[] output = null;
			try{
			for(int n = 0;n < sprites2;n++)
			{
				String filename = String.format("%schara%schara_%02db_%02d.pk3", 
						root,SEPARATOR,num,n);
				if(!(new File(filename).exists()))
				{
					filename = String.format("%schara_%02db_%02d.pk3",root,num,n);
				}
				if(!(new File(filename).exists()))
				{
					return null;
				}
				baos.write(Unpk3.decompress(FileTools.openFile(filename)));
			}
			output = baos.toByteArray();
			baos.close();
			}
			catch(IOException e)
			{
				e.printStackTrace();
			}
			return ByteBuffer.wrap(output);
		}
		public ByteBuffer getSpriteFile3() {
			if(sprites3 == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			byte[] output = null;
			try{
			for(int n = 0;n < sprites3;n++)
			{
				String filename = String.format("%schara%schara_%02de_%02d.pk3", 
						root,SEPARATOR,num,n);
				if(!(new File(filename).exists()))
				{
					filename = String.format("%schara_%02de_%02d.pk3",root,num,n);
				}
				if(!(new File(filename).exists()))
				{
					return null;
				}
				baos.write(Unpk3.decompress(FileTools.openFile(filename)));
			}
			output = baos.toByteArray();
			baos.close();
			}
			catch(IOException e)
			{
				e.printStackTrace();
			}
			return ByteBuffer.wrap(output);
		}
		public ByteBuffer getSpriteFile4() {
			if(sprites4 == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			byte[] output = null;
			try{
			for(int n = 0;n < sprites4;n++)
			{
				String filename = String.format("%schara%schara_%02dp_%02d.pk3", 
						root,SEPARATOR,num,n);
				if(!(new File(filename).exists()))
				{
					filename = String.format("%schara_%02dp_%02d.pk3",root,num,n);
				}
				if(!(new File(filename).exists()))
				{
					return null;
				}
				baos.write(Unpk3.decompress(FileTools.openFile(filename)));
			}
			output = baos.toByteArray();
			baos.close();
			}
			catch(IOException e)
			{
				e.printStackTrace();
			}
			return ByteBuffer.wrap(output);
		}
		public ByteBuffer getAnimationFile() {
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%schara%sact_%02d.pk3", 
					root,SEPARATOR,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%sact_%02d.pk3", root, num);
			}
			if(!(new File(filename).exists()))
			{
				return null;
			}
			return ByteBuffer.wrap(Unpk3.decompress(FileTools.openFile(filename)));
		}
		public ByteBuffer getPaletteFile() {
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%schara%schara_%02d.pal", 
					root,SEPARATOR,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%schara_%02d.pal",root,num);
			}
			if(!(new File(filename).exists()))
			{
				return null;
			}
			return FileTools.openFile(filename);
		}
		public ByteBuffer getPaletteFile2() {
			if(sprites2 == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%schara%schara_%02db.pal", 
					root,SEPARATOR,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%schara_%02db.pal",root,num);
			}
			if(!(new File(filename).exists()))
			{
				return null;
			}
			return FileTools.openFile(filename);
		}
		public ByteBuffer getPaletteFile3() {
			if(sprites3 == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%schara%schara_%02de.pal", 
					root,SEPARATOR,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%schara_%02de.pal",root,num);
			}
			if(!(new File(filename).exists()))
			{
				return null;
			}
			return FileTools.openFile(filename);
		}
		public ByteBuffer getPaletteFile4() {
			if(sprites4 == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%schara%schara_%02dp.pal", 
					root,SEPARATOR,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%schara_%02dp.pal",root,num);
			}
			if(!(new File(filename).exists()))
			{
				return null;
			}
			return FileTools.openFile(filename);
		}
		public ByteBuffer getSpriteTable() {
			if(sprites1 == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%schara%schara_%02d.tbl", 
					root,SEPARATOR,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%schara_%02d.tbl",root,num);
			}
			if(!(new File(filename).exists()))
			{
				return null;
			}
			return FileTools.openFile(filename);
		}
		public ByteBuffer getSpriteTable2() {
			if(sprites2 == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%schara%schara_%02db.tbl", 
					root,SEPARATOR,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%schara_%02db.tbl",root,num);
			}
			if(!(new File(filename).exists()))
			{
				return null;
			}
			return FileTools.openFile(filename);
		}
		public ByteBuffer getSpriteTable3() {
			if(sprites3 == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%schara%schara_%02de.tbl", 
					root,SEPARATOR,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%schara_%02de.tbl",root,num);
			}
			if(!(new File(filename).exists()))
			{
				return null;
			}
			return FileTools.openFile(filename);
		}
		public ByteBuffer getSpriteTable4() {
			if(sprites4 == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%schara%schara_%02dp.tbl", 
					root,SEPARATOR,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%schara_%02dp.tbl",root,num);
			}
			if(!(new File(filename).exists()))
			{
				return null;
			}
			return FileTools.openFile(filename);
		}
		public String getName() {
			return name;
		}
	}
	JFileChooser chooser = new JFileChooser();
	File root=null;
	boolean loaded = false;
	ActFileDB anims;
	public void showDialog(Component parent) {
		chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        int returnVal = chooser.showOpenDialog(parent);
        if(returnVal == JFileChooser.APPROVE_OPTION) {
        	assets.setFile(chooser.getSelectedFile());
        	if(!loaded)
        		initMenu();
    		//Now we can load the character.
        	loaded=true;
        }
	}
	public static void main(String args[])throws IOException
	{
		Loader a = Loader.getInstance();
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
		a.setFile(new File(filename));
		Character c = Loader.Characters.KUON;
		FileOutputStream fos = new FileOutputStream(new File(c.getName()+".ACT"));
		fos.write(c.getAnimationFile().array());
	}
	public void setFile(File f)
	{
		assets.root = f;
	}
	public static Loader getInstance(){
		if(assets == null)
			assets = new Loader();
		return assets;
	}
	public static void removeInstance(){
		assets = null;
	}
	
	public ArrayList<Animation> getAnimations(final Character character)
	{
		anims = new ActFileDB(character);
		return anims.getAnimations();
	}

	@Override
	public Character[] getCharacters() {
		if(loaded)
			return Loader.Characters.values();
		return new Character[0];
	}

	@Override
	public void setPalette(int n) {
		if(loaded)
			if(anims != null)
				anims.setPalette(n);
	}

	@Override
	public int getMaxPalettes() {
		return anims.getMaxPalettes();
	}
	public void addMenu(JMenuBar menubar)
	{
		menubar.add(boxes);
	}
	public void initMenu() {
		boxes = new JMenu("Show Boxes");
		JMenuItem push = new JMenuItem("Push Box");
		JMenuItem hitbox = new JMenuItem("Collision Boxes");
		JMenuItem attack = new JMenuItem("Attack Boxes");
		JMenuItem clash = new JMenuItem("Clash Boxes");
		JMenuItem proj = new JMenuItem("Projectile Deflect Boxes");
		JMenuItem misc = new JMenuItem("Miscellaneous Boxes");
		
		push.addActionListener(this);
		hitbox.addActionListener(this);
		attack.addActionListener(this);
		clash.addActionListener(this);
		proj.addActionListener(this);
		misc.addActionListener(this);
		
		boxes.add(push);
		boxes.add(hitbox);
		boxes.add(attack);
		boxes.add(clash);
		boxes.add(proj);
		boxes.add(misc);
		
		flags = new boolean[6];
		for(int n = 0;n < 6;n++)
		{
			flags[n] = true;
		}
	}
	public void removeMenu(JMenuBar menubar)
	{
		menubar.remove(boxes);
	}
	@Override
	public void actionPerformed(ActionEvent arg0) {
		String command = arg0.getActionCommand();
		if(command.equals("Push Box"))
		{
			flags[0] = !flags[0];
		}
		else if(command.equals("Collision Boxes"))
		{
			flags[1] = !flags[1];
		}
		else if(command.equals("Attack Boxes"))
		{
			flags[2] = !flags[2];
		}
		else if(command.equals("Clash Boxes"))
		{
			flags[3] = !flags[3];
		}
		else if(command.equals("Projectile Deflect Boxes"))
		{
			flags[4] = !flags[4];
		}
		else if(command.equals("Miscellaneous Boxes"))
		{
			flags[5] = !flags[5];
		}
	}
}
