package GUI;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.Thread.State;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

import Arcana.ArcanaFrame;
import Generic.Animation;
import Generic.Character;
import Generic.Loadable;

public class FrameViewer extends JPanel implements ActionListener, ItemListener, KeyListener, WindowListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	static JMenuBar menubar;
	static JComboBox<Animation> fileView;
	static JComboBox<Character> characters;
	static JComboBox<Integer> palettes;
	static ViewPanel viewPanel;

	Loadable game;
	Animation animation;
	Character character;
	ArrayList<String> plugins;
	HashMap<Integer, String> names;

	Thread animatorThread;
	Animator animator;

	long totalmem = Runtime.getRuntime().maxMemory();

	JFileChooser chooser = new JFileChooser();

	final FileNameExtensionFilter pk3Filter = new FileNameExtensionFilter(
			"Arcana Heart Files", "pk3");

	private FrameViewer() {
		initGui();
		addKeyListener(this);
		animator = new Animator(this);
		startAnimatorThread();
	}

	private void startAnimatorThread() {
		if(animatorThread == null) {
			animatorThread = new Thread(animator);
			animatorThread.setDaemon(true);
		} else if(animatorThread.getState() == State.TERMINATED) {
			animatorThread = new Thread(animator);
			animatorThread.setDaemon(true);
		}

		if(animatorThread.getState() == State.NEW) {
			animatorThread.start();
		}
	}

	private int animframe = 0,timing = 0;

	public void update() {
		timing++;

		if(animation != null)
		{
			int prev = animframe;
			animframe = animation.getFrameNum(timing);
			ArcanaFrame f = (ArcanaFrame) animation.getFrame(animframe);
			if(f!= null)
				if(prev!=animframe)
				{
					if(animframe == 0)
						viewPanel.resetMove();
					if(f.getVelFlag() == 3)
					{
						viewPanel.setXvel(f.getXvel());
						viewPanel.setYvel(f.getYvel());
						viewPanel.setXacc(f.getXacc());
						viewPanel.setYacc(f.getYacc());
					}
					else if(f.getVelFlag() == 1)
					{
						viewPanel.setXvel(0);
						viewPanel.setYvel(0);
						viewPanel.setXacc(0);
						viewPanel.setYacc(0);
					}
					else if(f.getVelFlag() == 0)
					{
						viewPanel.addXvel(f.getXvel());
						viewPanel.addYvel(f.getYvel());
						viewPanel.addXacc(f.getXacc());
						viewPanel.addYacc(f.getYacc());
					}
				}
			viewPanel.setFlags(game.getMenuFlags());
			viewPanel.setFrame(animation.getFrame(animframe));
		}
	}

	void initGui()
	{
		this.setFocusable(false);
		plugins = new ArrayList<String>();
		try {
			BufferedReader br = new BufferedReader(new FileReader(new File("capabilities.cap")));
			while(br.ready())
			{
				plugins.add(br.readLine());
			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		//setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setLayout(new BorderLayout());
		menubar = new JMenuBar();
		menubar.setFocusable(false);
		JMenu load = new JMenu("Load");
		for(String n:plugins)
		{
			String[] parts = n.split(",");
			try {
				Class.forName(parts[0]+".Loader");
				load.add(addListener(new JMenuItem(parts[1]),parts[0]));
			} catch (ClassNotFoundException e1) {
			}
		}
		menubar.add(load);

		JMenu image = new JMenu("Image");
		image.add(addListener(new JMenuItem("Save Screenshot (F9)"),"screenshot"));
		menubar.add(image);

		characters = new JComboBox<Character>();
		characters.setSize(40,30);
		characters.addItemListener(this);
		characters.setRenderer(new CharacterListRenderer());
		characters.setFocusable(false);

		fileView = new JComboBox<Animation>();
		fileView.setSize(120, 30);
		fileView.addItemListener(this);
		fileView.setRenderer(new FileListRenderer());
		fileView.setFocusable(false);

		palettes = new JComboBox<Integer>();
		palettes.setSize(10,30);
		palettes.addItemListener(this);
		palettes.setFocusable(false);

		viewPanel = new ViewPanel();

		JMenu debug = new JMenu("Debug");
		JMenuItem showAxis = new JMenuItem("Show Axis");
		showAxis.setActionCommand("axis");
		showAxis.addActionListener(viewPanel);
		JMenuItem showDebug = new JMenuItem("Show Debug Information");
		showDebug.setActionCommand("debug");
		showDebug.addActionListener(viewPanel);

		debug.add(showAxis);
		debug.add(showDebug);

		menubar.add(debug);

		//Container contentPane = getContentPane();
		JPanel lists = new JPanel();
		lists.setLayout(new BoxLayout(lists, BoxLayout.X_AXIS));
		lists.setFocusable(false);
		lists.add(characters);
		lists.add(fileView);
		lists.add(palettes);

		add(lists, BorderLayout.PAGE_START);
		add(viewPanel, BorderLayout.CENTER);

		setFocusable(true);
	}
	AbstractButton addListener(AbstractButton n,String actionCommand)
	{
		n.addActionListener(this);
		n.setActionCommand(actionCommand);
		return n;
	}

	void saveScreenshot()
	{
		Generic.Frame f = animation.getFrame(animframe);
		BufferedImage save = f.getIdealCanvas(game.getMenuFlags());
		int shotnumber=0;
		String folder = "screenshots";
		File outfolder = new File(folder);
		outfolder.mkdirs();
		boolean success = false;
		while(!success)
		{
			String path = String.format("%s/shot%03d.png",folder,shotnumber++);
			File outfile = new File(path);
			if(outfile.exists())
				continue;
			else
			{
				try {
					ImageIO.write(save, "png", outfile);
				} catch (IOException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
				success = true;
			}
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if(e.getActionCommand().equals("screenshot"))
		{
			saveScreenshot();
		}
		else
		{
			if(game != null)
			{
				game.removeMenu(menubar);
			}
			String gamename = e.getActionCommand();
			Class<?> c=null;
			try {
				c = Class.forName(gamename+".Loader");
			} catch (ClassNotFoundException e1) {
				System.err.println("Loader not found for "+gamename);
				return;
			}
			System.out.println(c.getName());
			Method getinstance;
			try {
				getinstance = c.getMethod("getInstance", new Class[0]);
				game = (Loadable) getinstance.invoke(c, new Object[0]);
			} catch (Exception e1) {
				e1.printStackTrace();
				return;
			}
			names = new HashMap<Integer,String>();
			File namelookupfile = new File(gamename+".nam");
			try {
				BufferedReader br = new BufferedReader(new FileReader(namelookupfile));
				while(br.ready()){
					String[] pair = br.readLine().split(",");
					if(pair.length == 2)
					{
						System.out.println(pair[0]+", "+pair[1]);
						names.put(new Integer(pair[0]), pair[1]);
					}
				}
			} catch (Exception e1) {

			}
			characters.removeAllItems();
			fileView.removeAllItems();
			viewPanel.setFrame(null);
			animation = null;
			game.showDialog(this);
			game.addMenu(menubar);
			Character[] charList = game.getCharacters();
			for(Character a:charList)
			{
				characters.addItem(a);
			}
			characters.setSelectedIndex(0);
		}
	}

	@Override
	public void itemStateChanged(ItemEvent arg0) {
		// TODO Auto-generated method stub
		Object o = arg0.getSource();
		if(o == fileView)
		{
			Object s = fileView.getSelectedItem();
			if(animation == s)
				return;
			if(s == null)
				return;
			if(s instanceof Animation)
			{
				if(animation != null)
				{
					animation.freeMemory();
				}
				animation = (Animation)s;
				animframe = 0;
				viewPanel.setFrame(animation.getFrame(animframe));
			}
		}
		if(o == characters)
		{
			Character c = (Character)characters.getSelectedItem();
			if(c == null)
				return;
			if(c == character)
				return;
			else
				new FileLoader(this,game,c).execute();
				//game.getAnimations(this, c);

		}
		if(o == palettes)
		{
			game.setPalette(palettes.getSelectedIndex());
			if(animation != null)
				animation.freeMemory();
		}
	}

	public synchronized void loadAnimations(ArrayList<Animation> animations, Character c) {
		if(animations != null)
		{
			character = c;
			fileView.removeAllItems();
			if(animation != null)
			{
				animation.freeMemory();
			}
			palettes.removeAllItems();

			for(Animation a:animations)
			{
				if(names.containsKey(new Integer(a.getIndex())))
				{
					a.setName(names.get(new Integer(a.getIndex())));
				}
				fileView.addItem(a);
			}
			fileView.setSelectedIndex(0);
			int max = game.getMaxPalettes();
			for(int n = 1;n < max;n++)
			{
				palettes.addItem(n);
			}
			if(palettes.getItemCount()>0)
			{
				palettes.setEnabled(true);
				palettes.setSelectedIndex(0);
			}
			else
				palettes.setEnabled(false);
		}
	}

	public void keyPressed(KeyEvent arg0) {
		int index;
		switch(arg0.getKeyCode())
		{
		case KeyEvent.VK_SPACE:
			viewPanel.resetMove();
			startAnimatorThread();
			if(!animator.isRunning())
				animframe = -1;
			animator.setRunning(!animator.isRunning());
			break;
		case KeyEvent.VK_LEFT:
			viewPanel.resetMove();
			animator.setRunning(false);
			animframe--;
			viewPanel.setFrame(animation.getFrame(animframe));
			break;
		case KeyEvent.VK_RIGHT:
			viewPanel.resetMove();
			animator.setRunning(false);
			animframe++;
			viewPanel.setFrame(animation.getFrame(animframe));
			break;
		case KeyEvent.VK_UP:
			viewPanel.resetMove();
			timing = 0;
			index= fileView.getSelectedIndex();
			if(index > 0)
				fileView.setSelectedIndex(index-1);break;
		case KeyEvent.VK_DOWN:
			viewPanel.resetMove();
			timing = 0;
			index= fileView.getSelectedIndex();
			if(index < fileView.getItemCount()-1)
				fileView.setSelectedIndex(index+1);break;
		case KeyEvent.VK_F9:
			saveScreenshot();break;
		}
	}

	public void keyReleased(KeyEvent arg0) {

	}

	public void keyTyped(KeyEvent arg0) {

	}

	public static void main(String args[])throws IOException
	{
		//System.setErr(new PrintStream(new BufferedOutputStream(new FileOutputStream("Log.txt"))));
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				JFrame window = new JFrame();
				window.setSize(768,768);
				window.setTitle("Arcana Heart Frame Display");
				window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
				FrameViewer fv = new FrameViewer();
				window.setContentPane(fv);
				window.addWindowListener(fv);
				window.setJMenuBar(menubar);
				window.setVisible(true);
			}
		});
	}

	@Override
	public void windowActivated(WindowEvent arg0) {
		// TODO Auto-generated method stub

	}

	@Override
	public void windowClosed(WindowEvent arg0) {
		System.exit(0);
	}

	@Override
	public void windowClosing(WindowEvent arg0) {
		// TODO Auto-generated method stub

	}

	@Override
	public void windowDeactivated(WindowEvent arg0) {
		// TODO Auto-generated method stub

	}

	@Override
	public void windowDeiconified(WindowEvent arg0) {
		// TODO Auto-generated method stub

	}

	@Override
	public void windowIconified(WindowEvent arg0) {
		// TODO Auto-generated method stub

	}

	@Override
	public void windowOpened(WindowEvent arg0) {
		// TODO Auto-generated method stub

	}
}
