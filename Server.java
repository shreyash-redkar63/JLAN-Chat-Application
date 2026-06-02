import java.io.*;
import java.net.*;
import java.util.*;

public class Server
{
    static Vector<BufferedWriter> clients = new Vector<BufferedWriter>();

    public static void main(String args[])
    {
        try
        {
            ServerSocket ss = new ServerSocket(5000);
            System.out.println("Server Started...");

            while(true)
            {
                Socket s = ss.accept();
                System.out.println("Client Connected");

                BufferedReader br = new BufferedReader(
                        new InputStreamReader(s.getInputStream()));

                BufferedWriter bw = new BufferedWriter(
                        new OutputStreamWriter(s.getOutputStream()));

                clients.add(bw);

                Thread t = new Thread(new Runnable()
                {
                    public void run()
                    {
                        String msg;

                        try
                        {
                            while((msg = br.readLine()) != null)
                            {
                                for(BufferedWriter client : clients)
                                {
                                    client.write(msg);
                                    client.newLine();
                                    client.flush();
                                }
                            }
                        }
                        catch(Exception e)
                        {
                            System.out.println("Client disconnected");
                        }
                    }
                });

                t.start();
            }
        }
        catch(Exception e)
        {
            System.out.println(e);
        }
    }
}