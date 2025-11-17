import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
	
	@SuppressWarnings("null")
	public void clientStart() {
		String host = "127.0.0.1";
		int port = 60591;
		Socket socket = null;
		ObjectOutputStream oostream = null;
		ObjectInputStream oistream = null;
		Scanner sc1 = null;
		
		Scanner sc = new Scanner(System.in);
		System.out.println("Enter the port number to connect to: <60591>");
		port = sc.nextInt();
		System.out.println("Enter the host address to connect to: <127.0.0.1>");
		host = sc.next();
		try { // socket to connect to server
			socket = new Socket(host, port);
			System.out.println("Connection established to: " + host + " at port: " + port);
			// streams to send/receive messages
			oostream = new ObjectOutputStream(socket.getOutputStream());
			ObjectInputStream objInputStream = new ObjectInputStream(socket.getInputStream());
			// Scanner & txt for messages
			sc1 = new Scanner(System.in);
			String txt;
			Message login = new Message(MessageType.LOGIN, Status.SENT, "Client Login Request: Please let me in :)");
			oostream.writeObject(login);
			// receive message from server to determine action
			Message loginReceipt = (Message) objInputStream.readObject();
			// if login is successful, login
			if (loginReceipt.getType() == MessageType.LOGIN && loginReceipt.getStatus() == Status.SUCCESS) {
				System.out.println("You may enter :) ");
				System.out.println("Enter any text to send to the server. \nLOGOUT to log out.");
				while(true) { // while loop to keep menu open
					txt = sc1.nextLine(); // read input to send messages to server
					if (!txt.equalsIgnoreCase("logout")) {
						Message txtMsg = new Message(MessageType.TEXT, Status.SENT, txt);
						oostream.writeObject(txtMsg);
						Message txtMsgReceipt = (Message) objInputStream.readObject();
						// if server received text display response
						if (txtMsgReceipt.getType() == MessageType.TEXT && txtMsgReceipt.getStatus() == Status.RECEIVED) {
							System.out.println("Server responded: " + txtMsgReceipt.getText());
						}
						else { // Debug when server does not receive text
							System.out.println("Server did not receive the message: " + txt);
							System.out.println("Debug Info: " );
							debugMessage(txtMsgReceipt);
						}
					} // end if not logout
					else { // Msg is logout
						Message logout = new Message(MessageType.LOGOUT, Status.SENT, "Client Logout Request: Please pick me up mom :O");
						oostream.writeObject(logout);
						Message logoutMsgReceipt = (Message) objInputStream.readObject();
						// if Server sends OK, end while loop
						if (logoutMsgReceipt.getType() == MessageType.LOGOUT && logoutMsgReceipt.getStatus() == Status.SUCCESS) {
							System.out.println("Client received logout approval. Logging out...");
							break;
						}
						// else debug message
						else {
							System.out.println("Server did not log you out.");
							System.out.println("Debug Info: ");
							debugMessage(logoutMsgReceipt);
						} // end if/else logout success
					} // end if/else message is logout request
				} // end while loop
			} // end if login message is success
			else {
				System.out.println("Cannot establish connection to: " + host + " on port: " + port);
				System.out.println("Closing program...");
			} // end if/else login message fails
		} // catch try statement exceptions
		catch (Exception e) {
			e.printStackTrace();
		} finally { 
			try { // close streams and scanners
				socket.close();
				sc1.close();
				sc.close();
				oistream.close();
				oostream.close();
			}
			catch (Exception e) {
				e.printStackTrace();
			}
		} // end finally
	} // end clientStart method
	
	public void debugMessage(Message msg) {
		System.out.println("Message Type: " + msg.getType());
		System.out.println("Message Status: " + msg.getStatus());
		System.out.println("Message Text: " + msg.getText());
	}
	
	public static void main(String[] args) {
		Client client = new Client();
		client.clientStart();
	}
}