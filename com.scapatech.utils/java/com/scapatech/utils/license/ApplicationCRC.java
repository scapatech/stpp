package com.scapatech.utils.license;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.MediaTracker;
import java.awt.SystemColor;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.UIManager;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

import com.scapatech.utils.Utilities;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.checktree.CheckRenderer;
import com.scapatech.utils.checktree.IconNode;
import com.scapatech.utils.crypto.cipher.Blowfish;
import com.scapatech.utils.crypto.digest.Crc32;
import com.scapatech.utils.crypto.digest.Digest;

public class ApplicationCRC extends Thread {

    private static final long CRC_SECRET = 0XFBEEF00128DEC1BEL;
    private static final int CRC_ROUNDS = 2;
	
	private static LicenseStreamHelper helper = new LicenseStreamHelper();

	public static boolean checkFileCRC(File f) {

		try {            

			File application_xml = f;
			String tmp = f.getCanonicalPath();
			int n = tmp.lastIndexOf(".");
			if (n == -1) {
				tmp = tmp+".crc";
			} else {
				tmp = tmp.substring(0,n);
				tmp = tmp + ".crc";
			}//end if
			File application_crc = new File(tmp);
	
			byte[] crc1 = null;
			byte[] crc2 = null;

            crc1 = ApplicationCRC.calculateCRCFromFile(application_xml);
            crc2 = ApplicationCRC.readCRCFromFile(application_crc);
		
		    if (ApplicationCRC.compareCRCs(crc1,crc2) == false) {
				return false;
		    }//end if

		} catch (Exception e) {
			return false;
		}
		
		return true;
	}//end method

	/**
	 *  Read a crc from a file	
	 */
	public static byte[] readCRCFromFile(File f) throws IOException {
		String fhex = helper.fileToHexString(f);	
		byte[] e_crc = helper.hexStringToByteArray(fhex);
        byte[] d_crc = helper.decryptWithCipher(new Blowfish(), CRC_SECRET, e_crc ,CRC_ROUNDS);

		ByteArrayInputStream bin = new ByteArrayInputStream(d_crc);
		int i = helper.readInt(bin);
        
       	byte[] b = null;
        if (i > 0) {
        	try {
    	    	b = helper.readAndCheckBytes(bin,i);
        	} catch (Throwable t) {
	        	throw new IOException("Invalid CRC file");
        	}//end try catch
        } else {
        	throw new IOException("Invalid CRC file");
        }//end if
        
		return b;
	}//end method
	
	/**
	 *  Read a file and calculate the CRC for it
	 */
	public static byte[] calculateCRCFromFile(File f) throws IOException {
		Digest crc = new Crc32();
		
		FileInputStream fin = new FileInputStream(f);
		
		int total = 0;
		int av = fin.available();
		byte[] fbytes = new byte[av];
		
		while (total < av) {
			
			int now = fin.read(fbytes,total,av-total);

			if (now > 0) total += now;
			
		}//end for

		//fbytes is now file in byte array format

        for (int i = 0; i < fbytes.length; i++) {
            crc.add(fbytes[i]);
        }//end for
		
		return crc.getDigest();
	}//end method

	
	/**
	 *  Compare two CRCs to see if they are equal
	 */
	public static boolean compareCRCs(byte[] crc1, byte[] crc2) {
		if (crc1.length != crc2.length) return false;
		for (int i = 0; i < crc1.length; i++) {
			if (crc1[i] != crc2[i]) return false;
		}//end for	
		return true;
	}//end method
	
	/**
	 *  Write a crc from a file	
	 */
	public static void writeCRCToFile(File f, byte[] d_crc) throws IOException {

		ByteArrayOutputStream bout = new ByteArrayOutputStream();

		helper.writeInt(bout,d_crc.length);
		helper.writeBytes(bout,d_crc);
		if (d_crc.length < 252)
			helper.writeNoise(252-d_crc.length,bout);

		byte[] tmp = bout.toByteArray();

        byte[] e_crc = helper.encryptWithCipher(new Blowfish(), CRC_SECRET, tmp, CRC_ROUNDS);
		String fhex = helper.byteArrayToHexString(e_crc);
		helper.hexStringToFile(f,fhex);
		
	}//end method
	
	public static void main(String[] args) {

		if (args.length == 2) {
			if (args[1].equals("3018913994376209622947058194476429954358237768582086044682963926")) {
				
				try {

					File f = new File(args[0]);
					byte[] b = calculateCRCFromFile(f);
					
					String s = f.getCanonicalPath();
					int n = s.lastIndexOf(".");
					if (n == -1) throw new Exception("no \".\" found in crc source name");
					s = s.substring(0,n);
					s = s+".crc";
					f = new File(s);
					writeCRCToFile(f,b);
					System.exit(0);
					
				} catch (Exception e) {
//					e.printStackTrace();
					System.exit(1);
				}
				
			} else {
				System.exit(1);	
			}
		}//end if

        // Set Look & Feel
        try
        {
            String  laf = UIManager.getSystemLookAndFeelClassName();
            UIManager.setLookAndFeel(laf);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

		ApplicationCRCGUI acg = new ApplicationCRCGUI();
		acg.setVisible(true);

/*		
		File f = new File(args[0]);
		
		try {
			String name = f.getCanonicalPath();
			
			if (name.endsWith("crc")) {

				System.out.println("Reading CRC from "+f.getName());

				byte[] b = readCRCFromFile(f);

				for (int i = 0; i < b.length; i++) {
					System.out.println("["+b[i]+"]");
				}//end for
				
			} else {			
				
				int tmp = name.lastIndexOf(".");
				if (tmp != -1) {
					name = name.substring(0,tmp+1);				
				}//end if
				name = name+"crc";
				File out = new File(name);

				System.out.println("Writing CRC to "+out.getName());
			
				byte[] b = calculateCRCFromFile(f);
				
				for (int i = 0; i < b.length; i++) {
					System.out.println("["+b[i]+"]");
				}//end for
				
				writeCRCToFile(out,b);
			
			}//end if
			
		} catch (IOException e) {
			System.out.println("Error creating CRC");
			e.printStackTrace();
		}//end try catch
*/		
	}//end main method

	public static class ApplicationCRCGUI extends JFrame implements WindowListener, ActionListener, Runnable {

		public static final boolean ROOT_DIR_ONLY = true;
		public static final boolean USE_HTML = true;

		Image icon_image;
		ImageIcon valid_image;
		ImageIcon invalid_image;
		ImageIcon disallowed_image;
		
		//
		// Mutex variables
		//
		Object MUTEX_all = new Object();

		//
		// Licensing
		//
		LicenseManager lmanager = new LicenseManager();
		ArrayList licenses = new ArrayList();
		
		//
		// GUI variables
		//
		GridBagLayout gbl = new GridBagLayout();
		GridBagConstraints gbc = new GridBagConstraints();

		JPanel main_panel = new JPanel();

		ArrayList xml_files;
		ArrayList xml_strings;

		IconNode xml_root = new IconNode("root");
		JTree main_tree;
		JScrollPane tree_scroll;
		CheckRenderer tree_renderer = new CheckRenderer(0,2);

		boolean auto_regen = false;
		
		JCheckBox full_path = new JCheckBox("show full path",false);
		JCheckBox auto_generate = new JCheckBox("auto re-generate",auto_regen);
		
		JButton add = new JButton("Add...");	
		JButton remove = new JButton("Remove");
		JButton create = new JButton("Generate CRCs");
		JButton licensing = new JButton("Licensing...");
		JButton update = new JButton("Update View");

		
		public ApplicationCRCGUI() {
			super("Scapa Connector CRC Creator");

			try {
				licenses = lmanager.getAllValidLicenses();
			} catch (Exception e) {}

			initImages();
			initGraphics();
			initEventHandling();
			
			(new Thread(this)).start();
		}
		
		public void initImages() {

			System.out.println("STANDARD PATH = "+Utilities.stdPath(""));

			icon_image = new ImageIcon(Utilities.stdPath("/etc/images/logo_16.gif")).getImage();
			invalid_image = new ImageIcon(Utilities.stdPath("/etc/images/invalid.gif"));
			valid_image = new ImageIcon(Utilities.stdPath("/etc/images/valid.gif"));
			disallowed_image = new ImageIcon(Utilities.stdPath("/etc/images/disallowed.gif"));

			if (invalid_image.getImageLoadStatus() == MediaTracker.ERRORED ||
				invalid_image.getImageLoadStatus() == MediaTracker.ABORTED) {
					
				System.out.println("LOADING IMAGES FROM CURRENT DIR");
				icon_image = new ImageIcon("etc/images/logo_16.gif").getImage();
				invalid_image = new ImageIcon("etc/images/invalid.gif");
				valid_image = new ImageIcon("etc/images/valid.gif");
				disallowed_image = new ImageIcon("etc/images/disallowed.gif");
			}

			if (invalid_image.getImageLoadStatus() == MediaTracker.ERRORED ||
				invalid_image.getImageLoadStatus() == MediaTracker.ABORTED) {
					
				System.out.println("CREATING BASIC FUNCTIONAL IMAGES");
				Image tmp = new BufferedImage(10,10,BufferedImage.TYPE_INT_ARGB);
				Graphics g = tmp.getGraphics();
				g.setColor(Color.red);
				g.fillRect(0,0,100,100);
				g.setColor(Color.black);
				g.setFont(new Font("Courier",Font.PLAIN,10));
				g.drawString("X",2,8);
				
				invalid_image = new ImageIcon(tmp);

				tmp = new BufferedImage(10,10,BufferedImage.TYPE_INT_ARGB);
				g = tmp.getGraphics();
				g.setColor(Color.green.darker());
				g.fillRect(0,0,100,100);

				valid_image = new ImageIcon(tmp);

				tmp = new BufferedImage(10,10,BufferedImage.TYPE_INT_ARGB);
				g = tmp.getGraphics();
				g.setColor(Color.black);
				g.fillRect(0,0,100,100);
				g.setColor(Color.white);
				g.setFont(new Font("Courier",Font.PLAIN,10));
				g.drawString("L",2,8);

				disallowed_image = new ImageIcon(tmp);
			}
			
		}//end method
		
		private void initGraphics() {

			setIconImage(icon_image);
			setBackground(SystemColor.control);

			Dimension parent = Toolkit.getDefaultToolkit().getScreenSize();

			int px = 0;
			int py = 0;
			int pw = (int)parent.getWidth();
			int ph = (int)parent.getHeight();
			int w = 540;
			int h = 350;
			
			setBounds(px + (pw/2) - (w/2), py + (ph/2) - (h/2),w,h);

			getContentPane().add(main_panel);

			main_tree = new JTree(xml_root);
			main_tree.setCellRenderer(tree_renderer);
			main_tree.setRootVisible(false);
if (ROOT_DIR_ONLY) {			
			main_tree.setSelectionModel(null);
}//end if

			tree_scroll = new JScrollPane(main_tree);

			searchForTreeData();
			updateTreeImage();

			Insets insets = new Insets(5,5,5,5);
			
			JPanel padding = new JPanel();

			gbc = new GridBagConstraints(0,0,1,6,1000,1000,gbc.NORTH,gbc.BOTH,insets,0,0);
			gbl.setConstraints(tree_scroll,gbc);
			gbc = new GridBagConstraints(1,0,1,1,1,1,gbc.NORTH,gbc.HORIZONTAL,insets,0,0);
			gbl.setConstraints(add,gbc);
			gbc = new GridBagConstraints(1,1,1,1,1,1,gbc.NORTH,gbc.HORIZONTAL,insets,0,0);
			gbl.setConstraints(remove,gbc);
			gbc = new GridBagConstraints(1,2,1,1,1,1,gbc.NORTH,gbc.HORIZONTAL,insets,0,0);
			gbl.setConstraints(create,gbc);
			gbc = new GridBagConstraints(1,3,1,1,1,1,gbc.NORTH,gbc.HORIZONTAL,insets,0,0);
			gbl.setConstraints(licensing,gbc);
			gbc = new GridBagConstraints(1,4,1,1,1,1,gbc.NORTH,gbc.HORIZONTAL,insets,0,0);
			gbl.setConstraints(update,gbc);
			gbc = new GridBagConstraints(1,5,1,1,1,1000,gbc.NORTH,gbc.HORIZONTAL,insets,0,0);
			gbl.setConstraints(padding,gbc);
			gbc = new GridBagConstraints(0,6,1,1,100,0,gbc.NORTH,gbc.HORIZONTAL,insets,0,0);
			gbl.setConstraints(full_path,gbc);
			gbc = new GridBagConstraints(0,7,1,1,100,0,gbc.NORTH,gbc.HORIZONTAL,insets,0,0);
			gbl.setConstraints(auto_generate,gbc);

			main_panel.setLayout(gbl);
			
			main_panel.add(tree_scroll);
			main_panel.add(full_path);
			main_panel.add(auto_generate);
if (!ROOT_DIR_ONLY) {			
			main_panel.add(add);
			main_panel.add(remove);
}//end if
			main_panel.add(create);
			main_panel.add(update);
			main_panel.add(licensing);

			main_panel.add(padding);
						
		}//end method
		
		private void initEventHandling() {
			
			addWindowListener(this);

			full_path.addActionListener(this);
			auto_generate.addActionListener(this);
			add.addActionListener(this);
			remove.addActionListener(this);
			create.addActionListener(this);
			licensing.addActionListener(this);
			update.addActionListener(this);
			
		}//end method

		public void run() {

			ArrayList al = new ArrayList();
	
			while (true) {
		
				try {
					Thread.sleep(500);
				} catch (Throwable t) {}
				
				try { 
					if (auto_regen) {
						
						//
						// The files have changed, e.g. one has been added or removed
						//
						if (al.size() != xml_files.size()) {

System.out.println("Size different, regenerating");
							
							//
							// Generate theCRCs
							//
							createAllCRCs();

							//
							// reset the last modified times for them all
							//
							al = new ArrayList();
							
							for (int i = 0; i < xml_files.size(); i++) {
								File f = (File)xml_files.get(i);
								al.add(new Long(f.lastModified()));
							}//end for							
							
						} else {

							//
							// We have last modifed times for all the files
							//
							boolean changed = false;

							//
							// See if any files have changed
							//
							for (int i = 0; i < al.size(); i++) {
								long prev = ((Long)al.get(i)).longValue();
								File f = (File)xml_files.get(i);
								long curr = f.lastModified();
										
								if (prev != curr) {
									changed = true;
								}//end if
								
							}//end for

							//
							// If any of them have changed, redo the CRCs
							//
							if (changed) {

System.out.println("Changed, regenerating");
								createAllCRCs();

								al = new ArrayList();
								
								for (int i = 0; i < xml_files.size(); i++) {
									File f = (File)xml_files.get(i);
									al.add(new Long(f.lastModified()));
								}//end for							
								
							}//end if
							
						}//end if
						
					}//end if
				} catch (Throwable t) {}
			}//end while
			
		}//end method
	
		private void setAutoGenerate(boolean b) {
			auto_regen = b;
		}//end method

		private void updateTreeImage() {

			synchronized(MUTEX_all) {

				xml_root.removeAllChildren();
				for (int i = 0; i < xml_strings.size(); i++) {
					String nname = (String)xml_strings.get(i);
//System.out.println(nname+" being checked - "+i+" "+xml_strings.size());
					IconNode tmp = new IconNode(nname);
					
					try {
						File parent = new File ( ((File)xml_files.get(i)).getParent() );
		
						String connector = parent.getName();
						
System.out.println("Trying to create application "+connector);
						Application apwrap = new Application((File)xml_files.get(i),connector,false);
//						Application apwrap = new Application(connector,false);
						connector = apwrap.getApplicationName();
						
						boolean licensed = false;
						
						//
						// <connector> is the real name of the connector now,
						// as specified in the application xml
						//
						for (int l = 0; l < licenses.size(); l++) {
							License license = (License)licenses.get(l);
							
							if (license.isValidUnder(true,true,0,0,connector)
								&& license.canSDKCreate()) {
								licensed = true;
								break;
							}//end if
						}//end for
						
						if (licensed) {
							if (checkFileCRC((File)xml_files.get(i))) {
								tmp.setIcon(valid_image);
							} else {
								tmp.setIcon(invalid_image);
							}//end if
						} else {
							tmp.setIcon(disallowed_image);
						}//end if
						
						xml_root.add(tmp);
					} catch (Throwable x) {
						System.out.println("invalid connector:"+nname);
						System.out.println("++++++++++++++++++INVALID CONNECTOR STACKTRACE");
						x.printStackTrace();
						System.out.println("INVALID CONNECTOR STACKTRACE++++++++++++++++++");
						
					}
				}//end for				

				DefaultTreeModel dtm = (DefaultTreeModel)main_tree.getModel();
				dtm.nodeStructureChanged(xml_root);

			}//end synch

			main_tree.repaint();
			
		}//end method
		
		private void searchForTreeData() {
			searchForTreeData(new File (Utilities.stdPath("applications")));
			if (!ROOT_DIR_ONLY) {
				searchForTreeData(new File ("."));
			}
		}//end method
	
		private void searchForTreeData(File file) {
			synchronized(MUTEX_all) {
				
				xml_files = new ArrayList();
				rsearchForTreeData(file);
				
				xml_strings = new ArrayList();
				boolean b = full_path.isSelected();
				
				for (int i = 0; i < xml_files.size(); i++) {
					
					try {
					
						File f = (File)xml_files.get(i);
						String name = "";
						if (b) {
							
							name = f.getCanonicalPath();
							
						} else {
							
							File tmp = f.getParentFile();
							if (tmp != null) {
								name = tmp.getName() + File.separatorChar;
							}//end if
							
							name = name + f.getName();
							
						}//end if
		
						xml_strings.add(name);
					
					} catch (IOException e) {
					
						System.out.println("removed "+i+" due to "+e);
						xml_files.remove(i);
						i--;
					
					}//end try catch
					
				}//end for

			}//end synch
	
		}//end method

		private void convertTreeData() {

			synchronized(MUTEX_all) {

				xml_strings = new ArrayList();
				boolean b = full_path.isSelected();
				
				for (int i = 0; i < xml_files.size(); i++) {
					
					try {
					
						File f = (File)xml_files.get(i);
						String name = "";
						if (b) {
							
							name = f.getCanonicalPath();
							
						} else {
							
							File tmp = f.getParentFile();
							if (tmp != null) {
								name = tmp.getName() + File.separatorChar;
							}//end if

							name = name + f.getName();
							
						}//end if
		
						xml_strings.add(name);
					
					} catch (IOException e) {
					
						System.out.println("removed "+i+" due to "+e);
						xml_files.remove(i);
						i--;
					
					}//end try catch
					
				}//end for

			}//end synch

		}//end method
		
		private void rsearchForTreeData(File file) {

			synchronized(MUTEX_all) {

				if (!file.exists()) return;
				if (file.isDirectory()) {
					
					//
					// Recurse on subdirectories
					//
					File[] files = file.listFiles();
					for (int i = 0; i < files.length; i++) {
						rsearchForTreeData(files[i]);
					}//end for
					
				} else {
					
					//
					// Add the file to the application xml tree
					//
					if (file.getName().equalsIgnoreCase("application.xml")) {
						xml_files.add(file);
					}//end if
					
				}//end if
				
			}//end synch
			
		}//end method

		private void createAllCRCs() {
			for (int i = 0; i < xml_files.size(); i++) {				

				File f = (File)xml_files.get(i);					

				try {
					File parent = new File ( ((File)xml_files.get(i)).getParent() );
	
					String connector = parent.getName();
					
					Application apwrap = new Application((File)xml_files.get(i),connector,false);
//					Application apwrap = new Application(connector,false);
					connector = apwrap.getApplicationName();
					
					boolean licensed = false;
					
					//
					// <connector> is the real name of the connector now,
					// as specified in the application xml
					//
					for (int l = 0; l < licenses.size(); l++) {
						License license = (License)licenses.get(l);
						
						if (license.isValidUnder(true,true,0,0,connector)
							&& license.canSDKCreate()) {
							licensed = true;
							break;
						}//end if
					}//end for
					
					if (licensed) {

						String name = f.getCanonicalPath();

						int tmp = name.lastIndexOf(".");
						if (tmp != -1) {
							name = name.substring(0,tmp+1);				
						}//end if
						name = name+"crc";
						File out = new File(name);
		
						byte[] b = calculateCRCFromFile(f);
						
						writeCRCToFile(out,b);

					}//end if

				} catch (Exception x) {
					
				}

			}//end for				

			convertTreeData();
			updateTreeImage();
		}//end method
		
		//
		// Event handling
		//
		public void windowOpened(WindowEvent e) {
		}
		public void windowClosed(WindowEvent e) {
		}
		public void windowClosing(WindowEvent e) {
			System.exit(0);
		}
		public void windowIconified(WindowEvent e) {
		}
		public void windowDeiconified(WindowEvent e) {
		}
		public void windowActivated(WindowEvent e) {
		}
		public void windowDeactivated(WindowEvent e) {
		}

		public void actionPerformed(ActionEvent e) {

			setCursor(Cursor.WAIT_CURSOR);

			try {

			if (e.getSource() == full_path) {
				
				convertTreeData();
				updateTreeImage();

			} else if (e.getSource() == auto_generate) {
				
				setAutoGenerate(auto_generate.isSelected());
				
			} else if (e.getSource() == licensing) {
				
				(new ShowAllLicensesDialog(this)).setVisible(true);
				try {
					licenses = lmanager.getAllValidLicenses();
				} catch (Exception x) {
					licenses = new ArrayList();	
				}//end try catch

				convertTreeData();
				updateTreeImage();

			} else if (e.getSource() == update) {
				
				convertTreeData();
				updateTreeImage();
				
			} else if (e.getSource() == create) {

				createAllCRCs();
				
			} else if (e.getSource() == add) {
				
				JFileChooser fc = new JFileChooser(Utilities.stdPath(""));
				fc.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
				fc.setMultiSelectionEnabled(true);
				fc.showOpenDialog(this);
				
				File[] files = fc.getSelectedFiles();

				ArrayList old_files = xml_files;
				ArrayList old_strings = xml_strings;
				xml_files = new ArrayList();
				xml_strings = new ArrayList();

				for (int i = 0; i < files.length; i++) {
					rsearchForTreeData(files[i]);
				}//end for

				for (int i = 0; i < old_files.size(); i++) {
					
					File of = (File)old_files.get(i);
					String os = (String)old_strings.get(i);
					
					boolean duplicate = false;
					
					for (int n = 0; n < xml_files.size(); n++) {
						
						File nf = (File)xml_files.get(n);
						if (of.equals(nf)) {
							duplicate = true;
							break;
						}//end if
						
					}//end for
					
					if (!duplicate) {
						xml_files.add(of);
						xml_strings.add(os);
					}//end if
					
				}//end for

				convertTreeData();
				updateTreeImage();
				
			} else if (e.getSource() == remove) {
				
				TreePath[] paths = main_tree.getSelectionPaths();
				
				for (int i = 0; i < paths.length; i++) {
					try {
						IconNode node = (IconNode)paths[i].getLastPathComponent();
						int n = xml_strings.indexOf(node.getUserObject());
						xml_strings.remove(n);
						xml_files.remove(n);						
					} catch (Exception x) {
					}
				}//end for

				convertTreeData();
				updateTreeImage();
				
			}//end if
			System.gc();

			} catch (Throwable t) {
				
			}

			setCursor(Cursor.DEFAULT_CURSOR);
	
		}//end method

		
	}//end inner class
	
}//end class