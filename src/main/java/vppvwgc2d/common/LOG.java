package vppvwgc2d.common;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;

public class LOG {
	static BufferedWriter logger;
	static boolean onOff = true;
	static boolean isStarted;

	public static boolean isLogging() {

        return isStarted;
	}

	public static void turnOn() {

        onOff = true;
	}

	public static void turnOff() {

        onOff = false;
	}


	public static void start(File dir, String filename, boolean toAppend) {
		if (onOff == false) {
			return;
		}
		logger = null;
		File file = new File(dir, filename);
		try {
			FileOutputStream fos = new FileOutputStream(file, toAppend);
			OutputStreamWriter osw = new OutputStreamWriter(fos);
			logger = new BufferedWriter(osw);
			isStarted = true;
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static void start(File file, boolean toAppend) {
		if (onOff == false) {
			return;
		}
		logger = null;
		try {
			FileOutputStream fos = new FileOutputStream(file, toAppend);
			OutputStreamWriter osw = new OutputStreamWriter(fos);
			logger = new BufferedWriter(osw);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static void flush() {
		try {
			logger.flush();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public static void end() {
		/**
		 * close the output stream
		 */
		if (onOff == false)
			return;
		try {
			logger.flush();
			logger.close();
			isStarted = false;
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static void writeln(String str) {
		/**
		 * output a line of str into file
		 */
		if (onOff == false)
			return;
		try {
			logger.write(str + "\r\n");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}

