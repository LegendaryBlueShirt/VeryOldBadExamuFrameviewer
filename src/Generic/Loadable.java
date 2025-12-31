package Generic;

import java.awt.Component;
import java.util.ArrayList;

import javax.swing.JMenuBar;

public abstract class Loadable {
	protected boolean[] flags;
	public abstract void showDialog(Component parent);
	public static Loadable getInstance(){
		return null;
	}
	public static void removeInstance(){
		
	}
	public abstract ArrayList<Animation> getAnimations(Character character);
	public abstract Character[] getCharacters();
	public abstract void setPalette(int n);
	public abstract int getMaxPalettes();
	public abstract void addMenu(JMenuBar menubar);
	public abstract void removeMenu(JMenuBar menubar);
	public boolean[] getMenuFlags()
	{
		return flags;
	}
}
