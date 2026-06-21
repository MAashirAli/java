package p;

import java.util.Scanner;

public class mainClass {

	public static void main(String[] args) {
		Scanner cin = new Scanner(System.in);
		message m = new message();
		int pin;
		int key=3;
		int attempts = 3;
		int defaultPin = 1234;
		int choise;
		System.out.println("=========> Msg Encoder/Decoder <=========");

		while (attempts > 0) {
			System.out.print("Enter your pin: ");
			if (cin.hasNextInt()) {
				pin = cin.nextInt();
				if (pin == defaultPin) {
					System.out.println("Correct PIN!");
					break;
				} else {
					attempts--;
					System.out.println("Wrong PIN! Remaining attempts: " + attempts);
				}
			} else {
				System.out.println("Numbers only!");
				cin.next();
			}
		}

		if (attempts == 0) {
			System.out.println("No attempts left. Exiting program.");
			System.exit(0);
		}

		do {
			System.out.println("\n=>1. Encode Message");
			System.out.println("=>2. Decode Message");
			System.out.println("=>3. Display History");
			System.out.println("=>4. Delete Message");
			System.out.println("=>5. Clear Message history");
			System.out.println("=>0. End");
			choise = cin.nextInt();
			String msg;
			switch (choise) {
			case 1:
				cin.nextLine();
				System.out.println("Enter Message :");
				msg = cin.nextLine();
				System.out.println("Encoded msg :" + m.encodeAscii(msg));
				break;
			case 2:
				System.out.println("Enter key :");
				int k=cin.nextInt();
				if(k!=key) {
					System.out.println("Wrong key ❌ ");
					break;
				}
				cin.nextLine();
				System.out.println("Enter encoded message :");
				msg = cin.nextLine();
				System.out.println("Encoded msg :" + m.decodeAscii(msg, key));
				break;
			case 3:
				m.display();
				break;
			case 4:
				System.out.println("Enter the decoded message you want to delete :");
				msg = cin.next();
				m.delete(msg);
				break;
			case 5:
				System.out.println("do you want to clear history..?(y/n)");
				String answer = cin.next();
				if (answer.equalsIgnoreCase("y")) {
					m.deleteAll();
				} else {
					System.out.println("Action Declined....");
				}
				break;
			case 0:
				System.out.println("Exiting");
				for (int i = 0; i < 10; i++) {
					System.out.print(".");
				}
				System.out.println("✅");
				System.exit(0);
				break;
			default:
				System.out.println("Invalid choise.!!");
				System.out.println("Want to Encode/Decode.?(y/n)😃");
				String ch = cin.next();
				if (!ch.equalsIgnoreCase("y")) {
					choise = 0;
					System.out.println("Ok then.. (Ap ki marzi 😐) Exiting");
					for (int i = 0; i < 10; i++) {
						System.out.print(".");
					}
					System.out.println("✅");

				}
			}

		} while (choise != 0);
	}
	
}
