package Arcana3;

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
		HEART	("Heart Aino","chara",0,8,5),
		SAKI	("Saki Tsuzura","chara",1,6,8),
		KAMUI	("Kamui Tokinomiya","chara",2,9,10),
		KONOHA	("Konoha","chara",3,5,7),
		MAORI	("Maori Kasuga","chara",4,6,5),
		MEIFANG	("Mei-Fang","chara",5,10,4),
		LILICA	("Lilica Felchenerow","chara",6,5,8),
		LIESELOTTE	("Lieselotte Achenbach","chara",7,4,3),
		YORIKO	("Yoriko Yasuzumi","chara",8,11,8),
		KIRA	("Kira Daidohji","chara",9,12,0),
		FIONA	("Fiona Mayfield","chara",10,8,12),
		MILDRED	("Mildred Avallone","chara",11,1),
		PETRA	("Petra Johanna Lagerkvist","chara",12,8,10),
		ZENIA	("Zenia Valov","chara",13,10,5),
		ANGELIA	("Angelia Avallone","chara",14,6,7),
		ELSA	("Elsa La Conti","chara",15,8,9),
		CLARICE	("Clarice Di Lanza","chara",16,10,7),
		CATHERINE	("Catherine Kyobashi","chara",17,15,3),
		DOROTHY	("Dorothy Albright","chara",18,5,4),
		AKANE	("Akane Inuwaka","chara",20,8,9),
		NAZUNA	("Nazuna Inuwaka","chara",21,15,5),
		PARACE	("Parace L'sia","chara",22,6,7),
		SCHARLACHROT	("Scharlachrot","chara",23,9,16),
		EKO	("Eko","chara",24,12,4),
		WEISS	("Weiss","chara",25,8,10),
		RAGNAROK	("Ragnarok","chara",27,1,2),
		//EFFECT	("Effects","effect",0,11,1,10), Will Fix Some Other Time
		LOVE	("Love - Partinias","tenshi",0,3,2),
		LIGHTNING	("Lightning - Bhanri","tenshi",1,2,2),
		TIME	("Time - Anutpada","tenshi",2,1,1),
		PLANT	("Plant - Moriomoto","tenshi",3,2,1),
		EARTH	("Earth - Ohtsuchi","tenshi",4,2,1),
		FIRE	("Fire - Lang-Gong","tenshi",5,3,2),
		WIND	("Wind - Tempestas","tenshi",6,2,2),
		DARK	("Dark - Gier","tenshi",7,3,1),
		EVIL	("Evil - Dieu Mort","tenshi",8,1,6),
		WATER	("Water - Niptra","tenshi",9,3,2),
		METAL	("Metal - Oreichalkos","tenshi",10,1,5),
		HOLY	("Holy - Zillael","tenshi",12,3,1),
		ICE	("Ice - Almacia","tenshi",13,5,1),
		HALO	("Halo - Mildred","tenshi",14,3,4),
		PUNISHMENT	("Punishment - Koshmar","tenshi",15,2,3),
		SIN	("Sin - Sorwat'","tenshi",16,2,1),
		MAGNET	("Magnetism - Medein","tenshi",17,2,1),
		MIRROR	("Mirror - Heliogabalus","tenshi",18,1,3),
		HALOB	("Halo - Mildred (Boss)","tenshi",19,3,4),
		TONE	("Tone - Phenex","tenshi",20,1,6),
		FLOWER	("Flower - Kayatushime","tenshi",21,3,3),
		FENRIR	("Fenrir - Baldur","tenshi",23,4,6),
		LUCK	("Luck - Saligrama","tenshi",24,1,14),
		TYR	("Tyr - Gottfried","tenshi",25,5,9),
		FENRIRB	("Fenrir - Baldur (Boss)","tenshi",26,4,6),
		ARAGNAROK	("Ragnarok - Ragnarok","tenshi",27,0,6);

		Loader assets = Loader.getInstance();
	    private int num,sprites=-1,sprites2=-1;
	    private String name;
	    private String subfolder;
	    boolean hasExtra = true;
	    Characters(String name,String subfolder,int num,int sprites) {
	        this.num = num;
	        this.sprites = sprites;
	        this.subfolder=subfolder;
	        this.name = name;
	        hasExtra = false;
	    }
	    Characters(String name,String subfolder,int num,int sprites,int sprites2) {
	        this.num = num;
	        this.sprites = sprites;
	        this.sprites2 = sprites2;
	        this.subfolder=subfolder;
	        this.name = name;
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
				String filename = String.format("%s%s%s%s_%02d_%02d.pk3", 
						root,subfolder,SEPARATOR,subfolder,num,n);
				if(!(new File(filename).exists()))
				{
					filename = String.format("%s%s_%02d_%02d.pk3",root,subfolder,num,n);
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
				String filename = String.format("%s%s%s%s_%02de_%02d.pk3", 
						root,subfolder,SEPARATOR,subfolder,num,n);
				if(!(new File(filename).exists()))
				{
					filename = String.format("%s%s_%02de_%02d.pk3",root,subfolder,num,n);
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
			String filename = String.format("%s%s%sact_%02d.pk3", 
					root,subfolder,SEPARATOR,num);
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
			String filename = String.format("%s%s%s%s_%02d.pal", 
					root,subfolder,SEPARATOR,subfolder,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%s%s_%02d.pal",root,subfolder,num);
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
			String filename = String.format("%s%s%s%s_%02de.pal", 
					root,subfolder,SEPARATOR,subfolder,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%s%s_%02de.pal",root,subfolder,num);
			}
			if(!(new File(filename).exists()))
			{
				return null;
			}
			return FileTools.openFile(filename);
		}
		public ByteBuffer getSpriteTable() {
			if(sprites == -1)
				return null;
			String root = assets.root.getAbsolutePath()+SEPARATOR;
			String filename = String.format("%s%s%s%s_%02d.tbl", 
					root,subfolder,SEPARATOR,subfolder,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%s%s_%02d.tbl",root,subfolder,num);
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
			String filename = String.format("%s%s%s%s_%02de.tbl", 
					root,subfolder,SEPARATOR,subfolder,num);
			if(!(new File(filename).exists()))
			{
				filename = String.format("%s%s_%02de.tbl",root,subfolder,num);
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
	ActFile3 anims;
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
		Character c = Loader.Characters.SCHARLACHROT;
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
		anims = new ActFile3(character);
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
