package Arcana2;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;

import javax.swing.JFileChooser;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;

import Util.FileTools;

import Arcana.ActFile;
import Decompress.Unpk3;
import GUI.FrameViewer;
import Generic.Animation;
import Generic.Character;
import Generic.Loadable;

public class Loader extends Loadable implements ActionListener{
	static Loader assets;
	JMenu boxes;
	final static String SEPARATOR = System.getProperty("file.separator");
	public enum Characters implements Character {
		HEART	("Heart Aino","chara",0,12),
		SAKI	("Saki Tsuzura","chara",1,9),
		KAMUI	("Kamui Tokinomiya","chara",2,14),
		KONOHA	("Konoha","chara",3,10),
		MAORI	("Maori Kasuga","chara",4,10),
		MEIFANG	("Mei-Fang","chara",5,12),
		LILICA	("Lilica Felchenerow","chara",6,11),
		LIESELOTTE	("Lieselotte Achenbach","chara",7,6),
		YORIKO	("Yoriko Yasuzumi","chara",8,11),
		KIRA	("Kira Daidohji","chara",9,11),
		FIONA	("Fiona Mayfield","chara",10,15),
		MILDRED	("Mildred Avallone","chara",11,5),
		PETRA	("Petra Johanna Lagerkvist","chara",12,15),
		ZENIA	("Zenia Valov","chara",13,14),
		ANGELIA	("Angelia Avallone","chara",14,11),
		ELSA	("Elsa La Conti","chara",15,15),
		CLARICE	("Clarice Di Lanza","chara",16,16),
		CATHERINE	("Catherine Kyobashi","chara",17,15),
		DOROTHY	("Dorothy Albright","chara",18,8),
		ANGELIAB	("Angelia Avallone (Boss)","chara",19,11),
		EFFECT	("Effects","effect",0,4,1,7),
		LOVE	("Love - Partinias","tenshi",0,4),
		LIGHTNING	("Lightning - Bhanri","tenshi",1,3),
		TIME	("Time - Anutpada","tenshi",2,2),
		PLANT	("Plant - Moriomoto","tenshi",3,4),
		EARTH	("Earth - Ohtsuchi","tenshi",4,3),
		FIRE	("Fire - Lang-Gong","tenshi",5,4),
		WIND	("Wind - Tempestas","tenshi",6,4),
		DARK	("Dark - Gier","tenshi",7,3),
		EVIL	("Evil - Dieu Mort","tenshi",8,6),
		WATER	("Water - Niptra","tenshi",9,4),
		METAL	("Metal - Oreichalkos","tenshi",10,5),
		ARCANA	("Mildred - Mildred","tenshi",11,3),
		HOLY	("Holy - Zillael","tenshi",12,4),
		ICE	("Ice - Almacia","tenshi",13,6),
		HALO	("Halo - Mildred","tenshi",14,6),
		PUNISHMENT	("Punishment - Koshmar","tenshi",15,5),
		SIN	("Sin - Sorwat'","tenshi",16,3),
		MAGNET	("Magnetism - Medein","tenshi",17,3),
		MIRROR	("Mirror - Heliogabalus","tenshi",18,3),
		HALOB	("Halo - Mildred (Boss)","tenshi",19,6);

		Loader assets = Loader.getInstance();
	    private int num,sprites,num2=-1,sprites2=-1;
	    private String name;
	    private String subfolder;
	    boolean hasExtra = false;
	    Characters(String name,String subfolder,int num,int sprites) {
	        this.num = num;
	        this.sprites = sprites;
	        this.subfolder=subfolder;
	        this.name = name;
	    }
	    Characters(String name,String subfolder,int num,int sprites,int num2,int sprites2) {
	        this.num = num;
	        this.sprites = sprites;
	        this.num2 = num2;
	        this.sprites2 = sprites2;
	        this.subfolder=subfolder;
	        this.name = name;
	        hasExtra = true;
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
			for(int n = 0;n < sprites;n++)
			{
				String filename = String.format("%s%s%s%s_%02d__%02d.pk3", 
						root,subfolder,SEPARATOR,subfolder,num,n);
				if(!(new File(filename).exists()))
				{
					filename = String.format("%s%s_%02d__%02d.pk3",root,subfolder,num,n);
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
				String filename = String.format("%s%s%s%s_%02d__%02d.pk3", 
						root,subfolder,SEPARATOR,subfolder,num2,n);
				if(!(new File(filename).exists()))
				{
					filename = String.format("%s%s_%02d__%02d.pk3",root,subfolder,num2,n);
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
			String filename = String.format("%s%s%sact_%02d.pk3", 
					root,subfolder,SEPARATOR,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%sact_%02d.pk3", root, num);
			}
			return ByteBuffer.wrap(Unpk3.decompress(FileTools.openFile(filename)));
		}
		public ByteBuffer getPaletteFile() {
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%s%s%s%s_%02d_.pal", 
					root,subfolder,SEPARATOR,subfolder,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%s%s_%02d_.pal",root,subfolder,num);
			}
			return FileTools.openFile(filename);
		}
		public ByteBuffer getPaletteFile2() {
			if(sprites2 == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%s%s%s%s_%02d_.pal", 
					root,subfolder,SEPARATOR,subfolder,num2);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%s%s_%02d_.pal",root,subfolder,num2);
			}
			return FileTools.openFile(filename);
		}
		public ByteBuffer getSpriteTable() {
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%s%s%s%s_%02d_.tbl", 
					root,subfolder,SEPARATOR,subfolder,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%s%s_%02d_.tbl",root,subfolder,num);
			}
			return FileTools.openFile(filename);
		}
		public ByteBuffer getSpriteTable2() {
			if(sprites2 == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%s%s%s%s_%02d_.tbl", 
					root,subfolder,SEPARATOR,subfolder,num2);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%s%s_%02d_.tbl",root,subfolder,num2);
			}
			return FileTools.openFile(filename);
		}
		public String getName() {
			return name;
		}
		@Override
		public ByteBuffer getSpriteFile3() {
			// TODO Auto-generated method stub
			return null;
		}
		@Override
		public ByteBuffer getSpriteFile4() {
			// TODO Auto-generated method stub
			return null;
		}
		@Override
		public ByteBuffer getPaletteFile3() {
			// TODO Auto-generated method stub
			return null;
		}
		@Override
		public ByteBuffer getSpriteTable3() {
			// TODO Auto-generated method stub
			return null;
		}
		@Override
		public ByteBuffer getPaletteFile4() {
			// TODO Auto-generated method stub
			return null;
		}
		@Override
		public ByteBuffer getSpriteTable4() {
			// TODO Auto-generated method stub
			return null;
		}
	}
	JFileChooser chooser = new JFileChooser();
	File root=null;
	boolean loaded = false;
	ActFile2 anims;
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
		anims = new ActFile2(character);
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
