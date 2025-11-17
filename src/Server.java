import java.io.*;
import java.net.*;
import java.util.Enumeration;
import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
	
	public void serverStart() {
		// threads for message carrying
		ExecutorService threadPool = Executors.newFixedThreadPool(10);
		// server socket
		try (ServerSocket serverSocket = new ServerSocket(60591)) {
			// Server info for debug
			InetAddress localHost = InetAddress.getLocalHost();
			System.out.println("Server running at IPv4 Address " + localHost.getHostAddress() + " at port " + serverSocket.getLocalPort());
			System.out.println("Server Socket awaiting connections...");
			
			while(true) { // await connections then hand to a thread
				threadPool.execute(new threadJob(serverSocket.accept()));
			}
		}
		catch (Exception e) {
			e.printStackTrace();
		} // end try/catch
		threadPool.shutdown();
	}
	
	private class threadJob implements Runnable {
		private Socket servSocket;
		public void run() {
			System.out.println("New Client connected: " + servSocket);
			try {
				// server output/input streams
				ObjectOutputStream sOPS = new ObjectOutputStream(servSocket.getOutputStream());
				ObjectInputStream sIPS = new ObjectInputStream(servSocket.getInputStream());
				// await login message
				Message login = (Message) sIPS.readObject();
				// output message when received
				System.out.println(login.getText());
				// check login message
				if (login.getType() == MessageType.LOGIN && login.getStatus() == Status.SENT) {
					System.out.println("Client successfully logged in: " + servSocket);
					login.setStatus(Status.SUCCESS);
					sOPS.writeObject(login); // return login success message to client
					Message msg;
				// while loop waiting for messages
					while((msg = (Message) sIPS.readObject()) != null) {
						// ignore login part after first, just output text
						if (msg.getType() == MessageType.LOGIN) continue;
						System.out.println(msg.getText());
						// change text messages to all caps and send back
						if (msg.getType() == MessageType.TEXT) {
							msg.setStatus(Status.RECEIVED);
							String capsText = msg.getText().toUpperCase();
							msg.setText(capsText);
							sOPS.writeObject(msg);
						}
						// else message is logout
						else {
						// create new logout success message and send back to initiate logout on client
							Message logoutMsg = new Message(MessageType.LOGOUT, Status.SUCCESS, "Server Approved Logout Request, Goodbye :)");
							sOPS.writeObject(logoutMsg);
							break;
						} // end if text / else logout
					} // end while loop
				// close i/o streams
				sIPS.close();
				sOPS.close();
				}
			// print debug if error
				else {
					System.out.println("Login failed. \nDebug Info: ");
					debugMessage(login);
				} // end if login message is valid
			}
			catch (Exception e) {
				e.printStackTrace();
			}
			finally { // close server socket
				try {
					servSocket.close();
					System.out.println("Client has successfully logged out: " + servSocket);
				}
				catch (Exception e) {
					e.printStackTrace();
				}
			}
		} // end run
		
		// constructor
		threadJob(Socket servSocket) {
			this.servSocket = servSocket;
		}
	}
		
		private void debugMessage(Message msg) {
			System.out.println("Message Type: " + msg.getType());
			System.out.println("Message Status: " + msg.getStatus());
			System.out.println("Message Text: " + msg.getText());
		}
		
	public static void main(String[] args) {
		Server server = new Server();
		server.serverStart();
	}
}