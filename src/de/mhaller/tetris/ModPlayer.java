package de.mhaller.tetris;

import java.io.IOException;

import com.vwp.sound.mod.modplay.Player;
import com.vwp.sound.mod.modplay.Scope;
import com.vwp.sound.mod.modplay.loader.InvalidFormatException;
import com.vwp.sound.mod.modplay.module.Instrument;
import com.vwp.sound.mod.modplay.player.PlayerException;
import com.vwp.sound.mod.sound.output.JavaSoundOutput;
import com.vwp.sound.mod.sound.output.SoundDataFormat;

final class ModPlayer implements Runnable {
	private int channels = 2;
	private boolean interpolate = true;
	private int rate = 44100;
	private int bits = 16;
	private double volume = 1;
	private double balance = 0.5;
	private double separation = 0.5;
	private int bufferTime = 500;
	private boolean[] mute = new boolean[256]; // all false
	// initially
	private int startPosition = 0;
	private double amplification = -1;
	private boolean writewav = false;
	private long maxtime = -1;
	private volatile boolean stop;

	public void run() {
		Player player = new com.vwp.sound.mod.modplay.Player();
		try {
			SoundDataFormat sdf = new SoundDataFormat(bits, rate, channels);

			JavaSoundOutput out = new JavaSoundOutput(sdf, bufferTime);

			if (!player.init(out, interpolate))
				throw new PlayerException("could not init player");

			if (!player.load(ModPlayer.class.getResourceAsStream("tetris.mod"), "tetris.mod"))
				throw new PlayerException("could not load module");

			player.setPosition(startPosition);
			player.setBalance(balance);
			player.setVolume(volume);
			player.setSeparation(separation);

			// set muting...
			player.mute(mute);

			int tracks = player.getModule().getTrackCount();
			Scope scope = new Scope(tracks, bufferTime + 200);

			long startTime = System.currentTimeMillis();
			do {
				if (maxtime != -1 && System.currentTimeMillis() - startTime > maxtime)
					break;

				// update scopes
				int position = player.getPosition();
				int division = player.getDivision();
				int tick = player.getTick();
				if (tick == 0) {
					scope.next();
					for (int n = 0; n < tracks; n++) {
						if (player.getNote(n) != Instrument.NO_NOTE) {
							scope.poke(n);
						}
					}
				}

			} while (!stop && player.play());
		} catch (PlayerException e) {
			e.printStackTrace();
		} catch (InvalidFormatException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		player.close();
	}

	public void stop() {
		stop=true;
	}

}