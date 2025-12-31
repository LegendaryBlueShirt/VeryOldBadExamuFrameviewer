package GUI;

import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

import javax.swing.SwingWorker;

import Generic.Animation;
import Generic.Loadable;
import Generic.Character;

public class FileLoader extends SwingWorker<ArrayList<Animation>, Void> {

	FrameViewer parent;
	Loadable loader;
	Character character;
	
	public FileLoader(FrameViewer parent, Loadable loader, Character character) {
		this.parent = parent;
		this.loader = loader;
		this.character = character;
	}
	
	@Override
	protected ArrayList<Animation> doInBackground() throws Exception {
		return loader.getAnimations(character);
	}
	
	@Override
    protected void done() {
		try {
			ArrayList<Animation> animations = get();
			parent.loadAnimations(animations, character);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ExecutionException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}
