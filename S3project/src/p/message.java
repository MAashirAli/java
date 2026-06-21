package p;

public class message {
	node first;
	String[] arr=new String[100];
	public String encodeAscii(String msg) {
		node n = new node();
		n.EncodedHistory=msg;
		String encoded = "";
		for (int i = 0; i < msg.length(); i++) {
			char ch = msg.charAt(i);
			if (ch != ' ') {
				int ascii = (int) ch;
				ascii += 3;
				ch = (char) ascii;
			}
			encoded += ch;
		}

		n.messageHistory = encoded;
		if (first == null) {
			first = n;
		} else {
			node temp = first;
			while (temp.nextAdress != null) {
				temp = temp.nextAdress;
			}
			temp.nextAdress = n;
		}
		return encoded;
	}

	public String decodeAscii(String msg, int key) {
		String decoded = "";
		for (int i = 0; i < msg.length(); i++) {
			char ch = msg.charAt(i);
			if (ch != ' ') {
				int ascii = (int) ch;
				ascii -= key;
				decoded += (char) ascii;
			} else {
				decoded += ' ';
			}
		}
		if (first == null) {
			return "No Msg in History";
		} else {
			node temp = first;
			while (temp != null) {
				if (temp.messageHistory.equals(msg)) {
					return decoded;
				}
				temp = temp.nextAdress;
			}
		}
		return "Msg not found in history..!";

	}

	public void display() {
		node temp = first;
		if (first == null) {
			System.out.println("No msg in history");
		} else {
			System.out.print("History :[");
			while (temp != null) {
				System.out.print(temp.EncodedHistory + " : ");
				System.out.print(temp.messageHistory);
				if (temp.nextAdress != null) {
					System.out.print(", ");
				}

				temp = temp.nextAdress;
			}
			System.out.print("]");
		}
	}

	public void delete(String msg) {
		if (first == null) {
			System.out.println("History empty");
			return;
		}
		if (first.messageHistory.equals(msg)) {
			first = first.nextAdress;
			System.out.println("Message deleted ✔");
			return;
		}
		node prev = first;
		node temp = first.nextAdress;

		while (temp != null) {
			if (temp.messageHistory.equals(msg)) {
				prev.nextAdress = temp.nextAdress;
				System.out.println("Message deleted ✔");
				return;
			}
			prev = temp;
			temp = temp.nextAdress;
		}
		System.out.println("Message not found ❌");
	}

	public void deleteAll() {
		if (first == null) {
			System.out.println("Already empty.");
		} else {
			first = null;
			System.out.println("History cleared.✔");
		}
	}
}
