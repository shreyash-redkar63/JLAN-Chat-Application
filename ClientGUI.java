import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ClientGUI extends JFrame implements ActionListener
{
    JTextArea textArea;
    JTextField textField;
    JButton sendButton;

    BufferedReader br;
    BufferedWriter bw;

    String username;

    public ClientGUI(String name)
    {
        username = name;

        setTitle("LAN Chat - " + username);
        setSize(400,400);
        setLayout(new BorderLayout());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Arial", Font.PLAIN, 14));

        textField = new JTextField();
        sendButton = new JButton("Send");

        add(new JScrollPane(textArea), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(textField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);

        add(panel, BorderLayout.SOUTH);

        sendButton.addActionListener(this);

        // ENTER KEY SEND
        textField.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                sendButton.doClick();
            }
        });

        setVisible(true);

        try
        {
            Socket s = new Socket("localhost",5000);

            br = new BufferedReader(
                    new InputStreamReader(s.getInputStream()));

            bw = new BufferedWriter(
                    new OutputStreamWriter(s.getOutputStream()));

            // USER JOIN MESSAGE
            bw.write(username + " joined the chat");
            bw.newLine();
            bw.flush();

            Thread t = new Thread(new Runnable()
            {
                public void run()
                {
                    String msg;

                    try
                    {
                        while((msg = br.readLine()) != null)
                        {
                            textArea.append(msg + "\n");

                            // AUTO SCROLL
                            textArea.setCaretPosition(textArea.getDocument().getLength());
                        }
                    }
                    catch(Exception e)
                    {
                    }
                }
            });

            t.start();
        }
        catch(Exception e)
        {
            System.out.println(e);
        }
    }

    public void actionPerformed(ActionEvent e)
    {
        try
        {
            // PREVENT EMPTY MESSAGE
            if(textField.getText().trim().equals(""))
                return;

            // TIMESTAMP
            String time = new SimpleDateFormat("HH:mm").format(new Date());

            String msg = "[" + time + "] " + username + ": " + textField.getText();

            bw.write(msg);
            bw.newLine();
            bw.flush();

            textField.setText("");
        }
        catch(Exception ex)
        {
        }
    }

    public static void main(String args[])
    {
        String name = JOptionPane.showInputDialog("Enter Username");
        new ClientGUI(name);
    }
}