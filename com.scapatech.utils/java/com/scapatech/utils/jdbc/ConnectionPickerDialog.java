package com.scapatech.utils.jdbc;

import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

import com.scapatech.utils.Utilities;


public class ConnectionPickerDialog extends JDialog implements ActionListener, KeyListener, WindowListener {

	GridBagLayout gbl = new GridBagLayout();
	GridBagConstraints gbc = new GridBagConstraints();

	JPanel main_panel = new JPanel();

	Frame parent;
	
	ButtonGroup group = new ButtonGroup();
	JRadioButton odbc = new JRadioButton("ODBC");
	JRadioButton generic = new JRadioButton("generic JDBC");

	JPanel button_panel = new JPanel();
	JButton cancel = new JButton("Cancel");
	JButton ok = new JButton("OK");

	JLabel namel = new JLabel("Name:");
	JTextField namef = new JTextField("");

	public ConnectionPickerDialog (Frame parent) {
		super(parent);
		this.parent = parent;
		initGraphics();
		initEventHandling();
	}

	private void initGraphics() {

		setTitle("Choose a Driver type");
		setModal(true);
		
		int w = 300;
		int h = 150;
		
		setBounds(Utilities.getCenteredBounds(w,h,parent.getBounds()));

		group.add(odbc);		
		group.add(generic);		

		main_panel.setLayout(gbl);
	
		Insets tmp = new Insets(5,3,0,5);		
		
		gbc = new GridBagConstraints(0,0,2,1,100,100,gbc.NORTH,gbc.BOTH,tmp,0,0);		
		gbl.setConstraints(odbc,gbc);
		gbc = new GridBagConstraints(0,1,2,1,100,100,gbc.NORTH,gbc.BOTH,tmp,0,0);		
		gbl.setConstraints(generic,gbc);
		gbc = new GridBagConstraints(0,2,1,1,100,100,gbc.NORTH,gbc.BOTH,tmp,0,0);		
		gbl.setConstraints(namel,gbc);
		gbc = new GridBagConstraints(1,2,1,1,1000,100,gbc.NORTH,gbc.BOTH,tmp,0,0);		
		gbl.setConstraints(namef,gbc);
		gbc = new GridBagConstraints(0,3,2,1,100,100,gbc.NORTH,gbc.BOTH,tmp,0,0);		
		gbl.setConstraints(button_panel,gbc);

		gbc = new GridBagConstraints(0,0,1,1,100,100,gbc.NORTH,gbc.BOTH,new Insets(7,20,7,5),0,0);		
		gbl.setConstraints(ok,gbc);
		gbc = new GridBagConstraints(1,0,1,1,100,100,gbc.NORTH,gbc.BOTH,new Insets(7,5,7,20),0,0);		
		gbl.setConstraints(cancel,gbc);

		button_panel.add(ok);
		button_panel.add(cancel);


		main_panel.add(odbc);
		main_panel.add(generic);
		main_panel.add(namel);
		main_panel.add(namef);
		main_panel.add(button_panel);


		getContentPane().add(main_panel);

		odbc.setSelected(true);
		generic.setSelected(false);
		
	}//end method

	private void initEventHandling() {
		ok.addActionListener(this);
		cancel.addActionListener(this);
		namef.addKeyListener(this);
		addWindowListener(this);
	}//end method

	public void actionPerformed(ActionEvent e) {
		Object o = e.getSource();
		
		if (o == ok) {

			if (odbc.isSelected()) {
				OdbcConnectionConfigurationPanel tmp = new OdbcConnectionConfigurationPanel();
				tmp.setName(namef.getText());
				chosen_panel = tmp;
			} else {
				GenericConnectionConfigurationPanel tmp = new GenericConnectionConfigurationPanel();
				tmp.setName(namef.getText());
				chosen_panel = tmp;
			}//end if

			setVisible(false);
			
		} else if (o == cancel) {
			chosen_panel = null;
			setVisible(false);
		}//end if
	}//end method

	JPanel chosen_panel = null;

	public JPanel getChosenPanel() {
		return chosen_panel;
	}//end method

	public void keyPressed(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_ENTER) {
			actionPerformed(new ActionEvent(ok,0,"none"));
		}
	}	

	public void keyReleased(KeyEvent e) {}
	public void keyTyped(KeyEvent e) {}


	public void windowActivated(WindowEvent e) {
		namef.grabFocus();
	}
	public void windowClosed(WindowEvent e) {}
	public void windowClosing(WindowEvent e) {}
	public void windowDeactivated(WindowEvent e) {}
	public void windowDeiconified(WindowEvent e) {
		namef.grabFocus();
	}
	public void windowIconified(WindowEvent e) {}
	public void windowOpened(WindowEvent e) {
		namef.grabFocus();
	}


}