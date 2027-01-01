import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Locale;

/*
 * MomoForm.java
 * -------------
 * This class is "bound" to MomoForm.form (the design you edit visually in IntelliJ).
 *
 * HOW THE TWO FILES WORK TOGETHER
 *   - MomoForm.form  = HOW THE SCREENS LOOK (layout, texts, colours, fonts, sizes).
 *                      Open it in IntelliJ and drag things around. The whole design
 *                      lives here, so the designer shows exactly what the app shows.
 *   - MomoForm.java  = WHAT THE SCREENS DO (clicks, checks, moving money).
 *
 * Every component in the form has a "field name" (the binding). The fields
 * below have EXACTLY the same names. IntelliJ creates those components for us
 * when the program starts, so we never write "new JButton()" ourselves.
 *
 * The form has EIGHT SCREENS stacked on top of each other (a CardLayout).
 * Only one is visible at a time:
 *     login, register, dashboard, action, confirm, summary, history, admin
 *
 * SEND, WITHDRAW and (for agents) CASH-IN use two screens:  "action" (type the details)
 * ->  "confirm" (check the details and enter your PIN).  DEPOSIT is done on the action screen alone.
 *
 * THREE KINDS OF USER (see Account, AgentAccount and AdminAccount):
 *     customer - the normal wallet:  send, deposit, withdraw, summary, history
 *     agent    - a customer who can also do CASH-IN for other customers and earns commission
 *     admin    - gets the "admin" screen: all accounts, unlock locked accounts, system totals
 */
public class MomoForm extends JFrame {

    // ==================================================================
    // COMPONENTS FROM THE FORM  (do NOT write "= new ..." on these lines)
    // ==================================================================

    // The panel holding all six screens, and the six screens themselves.
    private JPanel rootPanel;
    private JPanel loginCard;
    private JPanel registerCard;
    private JPanel dashboardCard;
    private JPanel actionCard;
    private JPanel confirmCard;
    private JPanel historyCard;

    // --- Login screen ---
    private JLabel titleLabel;
    private JLabel taglineLabel;
    private JLabel logoLabel;                // the "K" logo square
    private JPanel loginFormPanel;           // the white card holding the login boxes
    private JTextField loginPhoneField;
    private JPasswordField loginPinField;
    private JLabel loginMessageLabel;
    private JButton loginButton;
    private JButton goRegisterButton;

    // --- Register screen ---
    private JLabel registerTitleLabel;
    private JLabel registerSubtitleLabel;
    private JPanel registerFormPanel;        // the white card holding the register boxes
    private JCheckBox regAgentCheck;         // tick it to register as an agent
    private JTextField regNameField;
    private JTextField regPhoneField;
    private JPasswordField regPinField;
    private JLabel regMessageLabel;
    private JButton createButton;
    private JButton backToLoginButton;

    // --- Dashboard screen ---
    private JLabel welcomeLabel;
    private JLabel nameLabel;
    private JLabel balanceLabel;
    private JLabel numberLabel;
    private JLabel commissionLabel;         // agents only: commission earned so far
    private JButton logoutButton;
    private JButton balanceToggleButton;
    private JButton sendButton;
    private JButton depositButton;
    private JButton withdrawButton;
    private JButton summaryButton;
    private JButton cashInButton;            // agents only
    private JPanel balanceCard;              // the lighter box that holds the balance
    private JButton seeAllButton;            // "See all" next to Recent activity
    private JScrollPane recentScroll;
    private JList<String> recentList;        // the last 4 transactions (drawn by TransactionRenderer)

    // --- Send / Deposit / Withdraw screen ---
    private JLabel actionTitleLabel;
    private JLabel actionSubtitleLabel;
    private JPanel actionFormPanel;          // the white card holding the send/withdraw/deposit boxes
    private JLabel availableLabel;
    private JLabel recipientLabel;
    private JTextField recipientField;
    private JLabel recipientNameLabel;     // shows the receiver's name under the phone box
    private JTextField amountField;
    private JButton quick10Button;
    private JButton quick20Button;
    private JButton quick50Button;
    private JButton quick100Button;
    private JLabel actionMessageLabel;
    private JButton confirmButton;          // shows "Continue" for Send/Withdraw, "Deposit" for Deposit
    private JButton actionBackButton;

    // --- Confirm screen (shown after "Continue" for Send and Withdraw) ---
    private JButton confirmPageBackButton;
    private JLabel confirmPageTitleLabel;
    private JLabel confirmPageSubtitleLabel;
    private JLabel confirmCaptionLabel;     // "You are sending" / "You are withdrawing"
    private JLabel confirmAmountLabel;      // the big amount
    private JPanel confirmSummaryPanel;     // the white box with the details
    private JLabel confirmNameCaption;
    private JLabel confirmNameLabel;        // receiver's name (Send) or your own name (Withdraw)
    private JLabel confirmNumberCaption;
    private JLabel confirmNumberLabel;
    private JLabel confirmAfterCaption;
    private JLabel confirmAfterLabel;       // balance after the transaction
    private JPasswordField confirmPinField;
    private JLabel confirmMessageLabel;
    private JButton confirmNowButton;
    private JButton confirmCancelButton;

    // --- History screen ---
    private JLabel historyTitleLabel;
    private JLabel historyCountLabel;
    private JScrollPane historyScroll;
    private JList<String> historyList;       // every transaction (drawn by TransactionRenderer)

    // --- Account summary screen ---
    private JPanel summaryCard;
    private JButton summaryBackButton;
    private JLabel summaryTitleLabel;
    private JLabel summarySubtitleLabel;
    private JPanel summaryFlowPanel;
    private JLabel summaryInLabel;
    private JLabel summaryOutLabel;
    private JProgressBar summaryBar;         // green = money in, red = money out
    private JPanel summaryBreakdownPanel;
    private JLabel summaryDepositsLabel;
    private JLabel summaryReceivedLabel;
    private JLabel summarySentLabel;
    private JLabel summaryWithdrawalsLabel;
    private JLabel summaryCashInCaption;     // the two cash-in rows are for agents only
    private JLabel summaryCashInLabel;
    private JLabel summaryCommissionCaption;
    private JLabel summaryCommissionLabel;
    private JLabel summaryCountLabel;

    // --- Admin console ---
    private JPanel adminCard;
    private JLabel adminTitleLabel;
    private JButton adminLogoutButton;
    private JLabel adminSubtitleLabel;
    private JPanel adminStatsPanel;
    private JLabel adminAccountsLabel;
    private JLabel adminMoneyLabel;
    private JLabel adminLockedLabel;
    private JLabel adminTransactionsLabel;
    private JScrollPane adminScroll;
    private JTable adminTable;               // every account (filled by refreshAdmin)
    private JLabel adminMessageLabel;
    private JButton adminUnlockButton;
    private JButton historyBackButton;

    // ==================================================================
    // OUR OWN DATA (these ARE created with "new", they are not in the form)
    // ==================================================================

    private final MoMoService service = new MoMoService(Storage.open());   // loads and saves accounts in MySQL
    private Account currentUser;                              // who is logged in (null = nobody)
    private String actionType = "SEND";                       // "SEND", "DEPOSIT", "WITHDRAW" or "CASHIN"
    private boolean balanceVisible = true;                    // is the balance shown or hidden?

    // The Send/Withdraw waiting on the confirm screen. Nothing is saved or moved
    // until the user enters the right PIN there.
    private String pendingRecipient = "";
    private String pendingReceiverName = "";
    private double pendingAmount = 0;

    // Colours used in code (same palette as the form).
    private static final boolean SEED_DEMO_DATA = true;     // add two demo accounts on the first run?
    private static final Color DANGER = new Color(0xC0392B);    // error messages
    private static final Color SUCCESS = new Color(0x16845B);   // good messages
    private static final Color BORDER = new Color(0xD9E2EC);    // thin outlines
    private static final Color TEAL = new Color(0x0F8B8D);      // brand colour (icons, focus outline)
    private static final Color MUTED = new Color(0x627D98);     // quiet grey text
    private static final Color TEXT = new Color(0x243B53);      // normal dark text

    // CONSTRUCTOR: runs when we write "new MomoForm()".
    // By the time the next line runs, IntelliJ has already built the form.
    public MomoForm() {
        super("Kpe's Studio MoMo");
        setContentPane(rootPanel);                        // the form's root panel becomes the window content
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   // closing the window ends the program
        setSize(420, 720);
        setLocationRelativeTo(null);                      // centre on the screen

        styleComponents();   // small touches the designer cannot do
        wireEvents();        // connect buttons to actions
        seedDemoData();      // ready-made demo accounts for quick demos (first run only)
        ensureAdmin();       // the app always has at least one admin account
        showCard("login");   // start on the login screen
    }

    // ==================================================================
    // SETUP
    // ==================================================================

    // Only the things the designer has no checkbox for. The COLOURS, FONTS, SIZES and LAYOUT
    // all live in MomoForm.form, so change those there, not here.
    private void styleComponents() {
        // 1. Flat buttons: no 3D bevel, no dotted focus box, a hand cursor.
        JButton[] allButtons = {
                loginButton, goRegisterButton, createButton, backToLoginButton, logoutButton,
                balanceToggleButton, sendButton, depositButton, withdrawButton, summaryButton, cashInButton, seeAllButton,
                summaryBackButton, adminLogoutButton, adminUnlockButton,
                quick10Button, quick20Button, quick50Button, quick100Button,
                confirmButton, actionBackButton, confirmPageBackButton, confirmNowButton,
                confirmCancelButton, historyBackButton
        };
        for (JButton button : allButtons) {
            button.setOpaque(true);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        // 2. Text-only "link" buttons: no padding, text pushed to the side they belong on.
        linkButton(actionBackButton, SwingConstants.LEFT);
        linkButton(confirmPageBackButton, SwingConstants.LEFT);
        linkButton(historyBackButton, SwingConstants.LEFT);
        linkButton(logoutButton, SwingConstants.RIGHT);
        linkButton(balanceToggleButton, SwingConstants.RIGHT);
        linkButton(seeAllButton, SwingConstants.RIGHT);
        linkButton(summaryBackButton, SwingConstants.LEFT);
        linkButton(adminLogoutButton, SwingConstants.RIGHT);
        linkButton(goRegisterButton, SwingConstants.CENTER);
        linkButton(backToLoginButton, SwingConstants.CENTER);

        // 3. The four dashboard shortcuts get an icon above their label and a thin outline.
        styleTile(sendButton, "send");
        styleTile(depositButton, "deposit");
        styleTile(withdrawButton, "withdraw");
        styleTile(summaryButton, "chart");
        styleTile(cashInButton, "cashin");

        // 4. Text boxes: a thin outline with padding inside, teal while you are typing in them.
        JTextField[] fields = {
                loginPhoneField, loginPinField, regNameField, regPhoneField, regPinField,
                recipientField, amountField, confirmPinField
        };
        for (JTextField field : fields) {
            field.setCaretColor(TEAL);
            setFieldBorder(field, BORDER);
            field.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) { setFieldBorder(field, TEAL); }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) { setFieldBorder(field, BORDER); }
            });
        }

        // 5. White cards get a thin outline so they lift off the grey page.
        JPanel[] whiteCards = {loginFormPanel, registerFormPanel, actionFormPanel, confirmSummaryPanel,
                summaryFlowPanel, summaryBreakdownPanel, adminStatsPanel};
        for (JPanel card : whiteCards) {
            card.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        }

        // 6. The two transaction lists.
        styleList(recentList, recentScroll);
        styleList(historyList, historyScroll);

        // 7. The summary bar (green share = money in, red rest = money out), the agent check box
        //    and the admin table.
        summaryBar.setMinimum(0);
        summaryBar.setMaximum(100);
        summaryBar.setBorderPainted(false);
        summaryBar.setStringPainted(false);
        summaryBar.setForeground(SUCCESS);
        summaryBar.setBackground(DANGER);
        regAgentCheck.setOpaque(false);
        regAgentCheck.setFocusPainted(false);
        styleAdminTable();

        // 8. A name that starts with "<html>" would be drawn as web code by a JLabel.
        //    This switch makes labels that show a person's name always show plain text.
        confirmNameLabel.putClientProperty("html.disable", Boolean.TRUE);
        recipientNameLabel.putClientProperty("html.disable", Boolean.TRUE);
        nameLabel.putClientProperty("html.disable", Boolean.TRUE);

        setMinimumSize(new Dimension(420, 720));
    }

    // A button that looks like plain text.
    private void linkButton(JButton button, int alignment) {
        button.setHorizontalAlignment(alignment);
        button.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
    }

    // A dashboard shortcut: icon on top, label underneath, thin outline around it.
    private void styleTile(JButton button, String iconType) {
        button.setIcon(drawIcon(iconType));
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setIconTextGap(8);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(10, 2, 8, 2)));
    }

    // Draws one of our line icons (see Icons.java) into a small picture.
    private Icon drawIcon(String iconType) {
        BufferedImage image = new BufferedImage(30, 30, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        Icons.draw(g2, iconType, 2, 2, 26, TEAL);
        g2.dispose();
        return new ImageIcon(image);
    }

    // Outline of a text box. The colour changes when the box is selected.
    private void setFieldBorder(JTextField field, Color lineColor) {
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(lineColor, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
    }

    // Makes a JList show transactions: custom rows, white background, slim scrollbar.
    private void styleList(JList<String> list, JScrollPane scroll) {
        list.setCellRenderer(new TransactionRenderer());
        list.setModel(new DefaultListModel<>());
        list.setBackground(Color.WHITE);
        list.setFocusable(false);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
    }

    // Puts the newest transactions into a list, newest first. "max" limits how many are shown.
    private void showTransactions(JList<String> list, ArrayList<String> history, int max) {
        DefaultListModel<String> model = new DefaultListModel<>();
        if (history.isEmpty()) {
            model.addElement(TransactionRenderer.EMPTY);       // a friendly "nothing yet" message
        } else {
            int shown = 0;
            for (int i = history.size() - 1; i >= 0 && shown < max; i--) {
                model.addElement(history.get(i));
                shown++;
            }
        }
        list.setModel(model);
        list.ensureIndexIsVisible(0);                          // scroll to the top
    }

    // Connects every button (and the Enter key) to the method that should run.
    private void wireEvents() {
        // Login and register
        loginButton.addActionListener(e -> doLogin());
        loginPinField.addActionListener(e -> doLogin());               // Enter key in the PIN box
        goRegisterButton.addActionListener(e -> showCard("register"));
        createButton.addActionListener(e -> doRegister());
        regPinField.addActionListener(e -> doRegister());
        backToLoginButton.addActionListener(e -> showCard("login"));

        // Dashboard
        logoutButton.addActionListener(e -> logout(null));
        balanceToggleButton.addActionListener(e -> {
            balanceVisible = !balanceVisible;                          // flip true <-> false
            updateBalance();
        });
        sendButton.addActionListener(e -> openAction("SEND"));
        depositButton.addActionListener(e -> openAction("DEPOSIT"));
        withdrawButton.addActionListener(e -> openAction("WITHDRAW"));
        summaryButton.addActionListener(e -> openSummary());
        cashInButton.addActionListener(e -> openAction("CASHIN"));      // agents only (hidden for others)
        seeAllButton.addActionListener(e -> openHistory());

        // Send / Deposit / Withdraw
        // Show the receiver's name as soon as a full phone number is typed.
        recipientField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { updateRecipientName(); }

            @Override
            public void removeUpdate(DocumentEvent e) { updateRecipientName(); }

            @Override
            public void changedUpdate(DocumentEvent e) { updateRecipientName(); }
        });
        quick10Button.addActionListener(e -> amountField.setText("10"));
        quick20Button.addActionListener(e -> amountField.setText("20"));
        quick50Button.addActionListener(e -> amountField.setText("50"));
        quick100Button.addActionListener(e -> amountField.setText("100"));
        confirmButton.addActionListener(e -> submitAction());
        amountField.addActionListener(e -> submitAction());
        actionBackButton.addActionListener(e -> showDashboard());

        // Confirm screen
        confirmNowButton.addActionListener(e -> finishTransaction());
        confirmPinField.addActionListener(e -> finishTransaction());     // Enter key in the PIN box
        confirmPageBackButton.addActionListener(e -> showCard("action"));   // go back and change the details
        confirmCancelButton.addActionListener(e -> {                        // give up: nothing is sent
            clearPending();
            showDashboard();
        });

        // History and summary
        historyBackButton.addActionListener(e -> showDashboard());
        summaryBackButton.addActionListener(e -> showDashboard());

        // Admin console
        adminLogoutButton.addActionListener(e -> logout(null));
        adminUnlockButton.addActionListener(e -> unlockSelected());
    }

    // Two demo accounts so you can show the app without registering first.
    private void seedDemoData() {
        // Accounts are now saved between runs. Only add the demo accounts when there are
        // none yet (the very first run), otherwise they would be registered twice.
        // To never add demo accounts, change SEED_DEMO_DATA to false.
        if (!SEED_DEMO_DATA || !service.isEmpty()) return;

        service.register("Ama Mensah", "0241111111", "1234");
        service.register("Kofi Boateng", "0242222222", "5678");
        Account ama = service.login("0241111111", "1234");
        Account kofi = service.login("0242222222", "5678");
        service.deposit(ama, 1500);
        service.deposit(kofi, 300);
        service.send(ama, "0242222222", 120);
        service.withdraw(kofi, 50);

        // A demo AGENT: the 'true' at the end registers an agent instead of a customer.
        service.register("Yaw Agent", "0244444444", "4444", true);
        Account yaw = service.login("0244444444", "4444");
        service.deposit(yaw, 5000);                         // the agent's float
        service.cashIn(yaw, "0241111111", 200);             // a cash-in for Ama, so there is history to see
    }

    // The app needs at least one admin. On the very first run this creates one.
    // CHANGE THE ADMIN PIN before showing the project to anyone (or log in and re-create it in the database).
    private void ensureAdmin() {
        try {
            if (!service.hasAdmin()) {
                service.createAdmin("System Admin", "0200000000", "9999");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Could not create the admin account: " + e.getMessage());
        }
    }

    // ==================================================================
    // SWITCHING SCREENS
    // ==================================================================

    // Shows one of the six screens: "login", "register", "dashboard", "action", "confirm" or "history".
    // These names are the "card names" you can see in the form's component tree.
    private void showCard(String name) {
        ((CardLayout) rootPanel.getLayout()).show(rootPanel, name);
    }

    // Fills the dashboard with the latest data and shows it.
    private void showDashboard() {
        if (currentUser.canAdminister()) {         // an admin has no wallet: send them to the admin console
            showAdmin();
            return;
        }
        nameLabel.setText(currentUser.getName());

        // Agents get an extra "Cash-in" shortcut and see the commission they have earned.
        boolean agent = currentUser.canCashIn();
        welcomeLabel.setText(agent ? "Welcome back  |  Agent" : "Welcome back");
        cashInButton.setVisible(agent);
        commissionLabel.setVisible(agent);
        commissionLabel.setText("Commission earned  " + money(currentUser.getCommission()));
        numberLabel.setText("MoMo number  " + formatPhone(currentUser.getPhone()));
        updateBalance();

        // Recent activity: the last 4 transactions, newest first.
        showTransactions(recentList, currentUser.getHistory(), 4);
        showCard("dashboard");
    }

    // Shows the balance, or dots when it is hidden.
    private void updateBalance() {
        balanceLabel.setText(balanceVisible ? money(currentUser.getBalance()) : "GHS ******");
        balanceToggleButton.setText(balanceVisible ? "Hide" : "Show");
    }

    // ==================================================================
    // LOGIN AND REGISTER
    // ==================================================================

    private void doLogin() {
        String phone = loginPhoneField.getText().trim();
        String pin = new String(loginPinField.getPassword());     // passwords are read as a char array
        try {
            // login() returns the Account if phone and PIN are right, otherwise it throws an error.
            currentUser = service.login(phone, pin);
            loginPinField.setText("");
            loginMessageLabel.setText(" ");
            showDashboard();
        } catch (IllegalArgumentException e) {
            setMessage(loginMessageLabel, e.getMessage(), true);
            loginPinField.setText("");
        } catch (IllegalStateException e) {
            setMessage(loginMessageLabel, "Database error: " + e.getMessage(), true);
            loginPinField.setText("");
        }
    }

    private void doRegister() {
        try {
            String phone = regPhoneField.getText().trim();
            service.register(regNameField.getText().trim(), phone, new String(regPinField.getPassword()),
                    regAgentCheck.isSelected());

            // Success: clear the form and go to the login screen with a green message.
            regNameField.setText("");
            regPhoneField.setText("");
            regPinField.setText("");
            regAgentCheck.setSelected(false);
            regMessageLabel.setText(" ");
            loginPhoneField.setText(phone);
            setMessage(loginMessageLabel, "Account created! Log in with your PIN.", false);
            showCard("login");
        } catch (IllegalArgumentException e) {
            setMessage(regMessageLabel, e.getMessage(), true);
        } catch (IllegalStateException e) {
            setMessage(regMessageLabel, "Database error: " + e.getMessage(), true);
        }
    }

    // Logs out and shows the login screen (with an optional message).
    private void logout(String message) {
        currentUser = null;
        balanceVisible = true;
        clearPending();
        if (message == null) {
            loginMessageLabel.setText(" ");
        } else {
            setMessage(loginMessageLabel, message, true);
        }
        showCard("login");
    }

    // ==================================================================
    // SEND / DEPOSIT / WITHDRAW  (one screen, three modes)
    // ==================================================================

    // Prepares the action screen for the chosen mode and shows it.
    private void openAction(String type) {
        actionType = type;

        // Texts that change with the mode.
        if (type.equals("SEND")) {
            actionTitleLabel.setText("Send money");
            actionSubtitleLabel.setText("Transfer to any MoMo number");
            confirmButton.setText("Continue");        // the details are checked on the next screen
        } else if (type.equals("CASHIN")) {
            actionTitleLabel.setText("Cash-in");
            actionSubtitleLabel.setText("Put a customer's cash into their wallet");
            confirmButton.setText("Continue");
        } else if (type.equals("DEPOSIT")) {
            actionTitleLabel.setText("Deposit");
            actionSubtitleLabel.setText("Add money to your wallet");
            confirmButton.setText("Deposit");
        } else {
            actionTitleLabel.setText("Withdraw");
            actionSubtitleLabel.setText("Cash out from your wallet");
            confirmButton.setText("Continue");        // the details are checked on the next screen
        }

        // Only SEND needs a recipient (hidden components take no space).
        // The PIN is no longer asked here. It is asked on the confirm screen.
        boolean needsRecipient = type.equals("SEND") || type.equals("CASHIN");
        recipientLabel.setText(type.equals("CASHIN") ? "Customer phone number" : "Recipient phone number");
        recipientLabel.setVisible(needsRecipient);
        recipientField.setVisible(needsRecipient);
        recipientNameLabel.setVisible(needsRecipient);

        // Start with empty boxes and the current balance.
        availableLabel.setText((type.equals("CASHIN") ? "Your float:  " : "Available balance:  ")
                + money(currentUser.getBalance()));
        recipientField.setText("");
        recipientNameLabel.setText(" ");
        amountField.setText("");
        actionMessageLabel.setText(" ");
        clearPending();
        showCard("action");
    }

    // The main button on the action screen was pressed ("Continue" or "Deposit").
    private void submitAction() {
        actionMessageLabel.setText(" ");       // forget any old error before checking again
        try {
            // 1. Check the typing first. Mistakes here must not use up a PIN attempt.
            double amount = parseAmount(amountField.getText().trim());

            if (actionType.equals("SEND")) {
                String recipient = recipientField.getText().trim();
                if (!recipient.matches("\\d{10}")) {
                    throw new IllegalArgumentException("Enter a valid 10-digit phone number");
                }
                if (recipient.equals(currentUser.getPhone())) {
                    throw new IllegalArgumentException("You cannot send money to yourself");
                }
                // Find out WHO owns this number. Throws an error if there is no such account.
                String receiverName = service.findName(recipient);
                checkEnoughMoney(amount);
                openConfirm(recipient, receiverName, amount);        // go to the confirm screen

            } else if (actionType.equals("CASHIN")) {
                String customer = recipientField.getText().trim();
                if (!customer.matches("\\d{10}")) {
                    throw new IllegalArgumentException("Enter a valid 10-digit phone number");
                }
                String customerName = service.findCustomerName(customer);   // must be a customer account
                checkEnoughMoney(amount);                                   // the agent's float must cover it
                openConfirm(customer, customerName, amount);

            } else if (actionType.equals("WITHDRAW")) {
                checkEnoughMoney(amount);
                openConfirm("", "", amount);                         // go to the confirm screen

            } else {
                // DEPOSIT has no confirm screen: the money is added straight away.
                service.deposit(currentUser, amount);
                showDashboard();
                showSuccess("Deposit successful", money(amount) + " added to your wallet\nNew balance: "
                        + money(currentUser.getBalance()));
            }

        } catch (IllegalArgumentException e) {
            setMessage(actionMessageLabel, e.getMessage(), true);
        } catch (IllegalStateException e) {
            setMessage(actionMessageLabel, "Database error: " + e.getMessage(), true);
        }
    }

    private void checkEnoughMoney(double amount) {
        if (amount > currentUser.getBalance()) {
            throw new IllegalArgumentException("Insufficient funds");
        }
    }

    // Fills the confirm screen with the details of the Send or Withdraw and shows it.
    // Nothing is sent yet. That only happens in finishTransaction(), after the PIN.
    private void openConfirm(String recipient, String receiverName, double amount) {
        pendingRecipient = recipient;
        pendingReceiverName = receiverName;
        pendingAmount = amount;

        double balanceAfter = currentUser.getBalance() - amount;
        confirmAmountLabel.setText(money(amount));
        confirmAfterLabel.setText(money(balanceAfter));
        confirmNumberCaption.setText("Phone number");

        if (actionType.equals("SEND")) {
            confirmPageTitleLabel.setText("Confirm transfer");
            confirmPageSubtitleLabel.setText("Check the details before you send");
            confirmCaptionLabel.setText("You are sending");
            confirmNameCaption.setText("Receiver");
            confirmNameLabel.setText(receiverName);
            confirmNumberLabel.setText(formatPhone(recipient));
            confirmAfterCaption.setText("Your balance after sending");
            confirmNowButton.setText("Confirm and send");
        } else if (actionType.equals("CASHIN")) {
            confirmPageTitleLabel.setText("Confirm cash-in");
            confirmPageSubtitleLabel.setText("You will earn " + money(AgentAccount.commissionFor(amount)) + " commission");
            confirmCaptionLabel.setText("You are cashing in");
            confirmNameCaption.setText("Customer");
            confirmNameLabel.setText(receiverName);
            confirmNumberLabel.setText(formatPhone(recipient));
            confirmAfterCaption.setText("Your float after cash-in");
            confirmNowButton.setText("Confirm cash-in");
        } else {
            confirmPageTitleLabel.setText("Confirm withdrawal");
            confirmPageSubtitleLabel.setText("Check the details before you withdraw");
            confirmCaptionLabel.setText("You are withdrawing");
            confirmNameCaption.setText("From account");
            confirmNameLabel.setText(currentUser.getName());
            confirmNumberLabel.setText(formatPhone(currentUser.getPhone()));
            confirmAfterCaption.setText("Your balance after withdrawing");
            confirmNowButton.setText("Confirm withdrawal");
        }

        confirmPinField.setText("");
        confirmMessageLabel.setText(" ");
        showCard("confirm");
        SwingUtilities.invokeLater(() -> confirmPinField.requestFocusInWindow());   // cursor in the PIN box
    }

    // "Confirm" was pressed on the confirm screen: check the PIN, then move the money.
    private void finishTransaction() {
        try {
            // 1. The PIN must have the right shape (a typing mistake must not use up an attempt).
            String pin = new String(confirmPinField.getPassword());
            if (!pin.matches("\\d{4}")) {
                throw new IllegalArgumentException("Enter your 4-digit PIN");
            }

            // 2. Check the PIN itself. 3 wrong PINs in a row lock the account.
            if (!service.verifyPin(currentUser, pin)) {
                if (currentUser.isLocked()) {
                    logout("Account locked after 3 wrong PIN attempts");
                    return;
                }
                confirmPinField.setText("");
                throw new IllegalArgumentException("Wrong PIN. Please try again.");
            }

            // 3. The PIN is right, so MoMoService moves the money.
            String title;
            String detail;
            if (actionType.equals("SEND")) {
                service.send(currentUser, pendingRecipient, pendingAmount);
                title = "Money sent";
                detail = money(pendingAmount) + " sent to " + pendingReceiverName
                        + " (" + formatPhone(pendingRecipient) + ")";
            } else if (actionType.equals("CASHIN")) {
                service.cashIn(currentUser, pendingRecipient, pendingAmount);
                title = "Cash-in successful";
                detail = money(pendingAmount) + " added to " + pendingReceiverName + "'s wallet\n"
                        + "Commission earned: " + money(AgentAccount.commissionFor(pendingAmount));
            } else {
                service.withdraw(currentUser, pendingAmount);
                title = "Withdrawal successful";
                detail = money(pendingAmount) + " withdrawn";
            }

            // 4. Tell the user, then go back to the dashboard (which now shows the new balance).
            clearPending();
            showDashboard();
            showSuccess(title, detail + "\nNew balance: " + money(currentUser.getBalance()));

        } catch (IllegalArgumentException e) {
            setMessage(confirmMessageLabel, e.getMessage(), true);
        } catch (IllegalStateException e) {
            setMessage(confirmMessageLabel, "Database error: " + e.getMessage(), true);
        }
    }

    // Forgets the transaction that was waiting for confirmation.
    private void clearPending() {
        pendingRecipient = "";
        pendingReceiverName = "";
        pendingAmount = 0;
    }

    // Shows "Kofi Boateng  (024 222 2222)" under the phone box while the user types.
    // Green = account found, red = problem.
    private void updateRecipientName() {
        if (currentUser == null) return;
        String phone = recipientField.getText().trim();
        if (phone.length() < 10) {
            recipientNameLabel.setText(" ");           // not a full number yet
            return;
        }
        if (phone.equals(currentUser.getPhone())) {
            setMessage(recipientNameLabel, "That is your own number", true);
            return;
        }
        try {
            if (actionType.equals("CASHIN")) {
                setMessage(recipientNameLabel, "Customer: " + service.findCustomerName(phone), false);
            } else {
                setMessage(recipientNameLabel, "Receiver: " + service.findName(phone), false);
            }
        } catch (IllegalArgumentException e) {
            setMessage(recipientNameLabel, e.getMessage(), true);
        }
    }

    // The "it worked" pop-up.
    protected void showSuccess(String title, String text) {
        JOptionPane.showMessageDialog(rootPanel, text, title, JOptionPane.INFORMATION_MESSAGE);
    }

    // Turns the typed text into a number, rounded to 2 decimal places.
    private double parseAmount(String text) {
        double amount;
        try {
            amount = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid amount");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        return Math.round(amount * 100.0) / 100.0;
    }

    // ==================================================================
    // HISTORY
    // ==================================================================

    // The "Account summary" screen: totals worked out from the transaction history.
    private void openSummary() {
        AccountSummary summary = AccountSummary.of(currentUser);
        boolean agent = currentUser.canCashIn();

        summarySubtitleLabel.setText("Based on " + summary.transactionCount
                + (summary.transactionCount == 1 ? " transaction" : " transactions"));
        summaryInLabel.setText(money(summary.moneyIn()));
        summaryOutLabel.setText(money(summary.moneyOut()));

        // The bar: how much of all the money that moved was money IN (green) versus OUT (red).
        double total = summary.moneyIn() + summary.moneyOut();
        summaryBar.setValue(total == 0 ? 0 : (int) Math.round(summary.moneyIn() * 100.0 / total));
        summaryBar.setBackground(total == 0 ? BORDER : DANGER);

        summaryDepositsLabel.setText(money(summary.deposits));
        summaryReceivedLabel.setText(money(summary.received));
        summarySentLabel.setText(money(summary.sent));
        summaryWithdrawalsLabel.setText(money(summary.withdrawals));
        summaryCountLabel.setText(String.valueOf(summary.transactionCount));

        // These two rows only make sense for agents.
        summaryCashInCaption.setVisible(agent);
        summaryCashInLabel.setVisible(agent);
        summaryCommissionCaption.setVisible(agent);
        summaryCommissionLabel.setVisible(agent);
        summaryCashInLabel.setText(money(summary.cashIns));
        summaryCommissionLabel.setText(money(summary.commission));

        showCard("summary");
    }

    // ==================================================================
    // ADMIN CONSOLE
    // ==================================================================

    private void showAdmin() {
        adminSubtitleLabel.setText("Signed in as " + currentUser.getName());
        adminMessageLabel.setText(" ");
        refreshAdmin();
        showCard("admin");
    }

    // Reads the system totals and every account from MoMoService into the screen.
    private void refreshAdmin() {
        SystemSummary summary = service.systemSummary(currentUser);
        adminAccountsLabel.setText(String.valueOf(summary.accounts));
        adminMoneyLabel.setText(money(summary.moneyHeld));
        adminLockedLabel.setText(String.valueOf(summary.lockedAccounts));
        adminTransactionsLabel.setText(String.valueOf(summary.transactions));

        DefaultTableModel model = (DefaultTableModel) adminTable.getModel();
        model.setRowCount(0);                                  // empty the table, then refill it
        for (Account account : service.allAccounts(currentUser)) {
            String role = account.getRole().substring(0, 1) + account.getRole().substring(1).toLowerCase();
            model.addRow(new Object[]{
                    account.getName(),
                    formatPhone(account.getPhone()),
                    role,
                    account.canAdminister() ? "-" : String.format(Locale.US, "%,.2f", account.getBalance()),
                    account.isLocked() ? "Locked" : "Active"
            });
        }
    }

    // "Unlock selected account" was pressed.
    private void unlockSelected() {
        int row = adminTable.getSelectedRow();
        if (row < 0) {
            setMessage(adminMessageLabel, "Select an account in the table first", true);
            return;
        }
        String phone = adminTable.getValueAt(row, 1).toString().replace(" ", "");
        try {
            service.unlock(currentUser, phone);
            refreshAdmin();
            setMessage(adminMessageLabel, "Account unlocked", false);
        } catch (IllegalArgumentException e) {
            setMessage(adminMessageLabel, e.getMessage(), true);
        } catch (IllegalStateException e) {
            setMessage(adminMessageLabel, "Database error: " + e.getMessage(), true);
        }
    }

    // The accounts table: read-only rows, light styling, locked accounts shown in red.
    private void styleAdminTable() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Name", "Phone", "Role", "Balance", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;                                  // the table is for reading only
            }
        };
        adminTable.setModel(model);
        adminTable.setRowHeight(30);
        adminTable.setShowGrid(false);
        adminTable.setIntercellSpacing(new Dimension(0, 0));
        adminTable.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        adminTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        adminTable.setSelectionBackground(new Color(0xE6F4F3));
        adminTable.setSelectionForeground(TEXT);
        adminTable.setFillsViewportHeight(true);
        adminTable.setBackground(Color.WHITE);

        JTableHeader header = adminTable.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(new Color(0xF4F7FA));
        header.setForeground(MUTED);
        header.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));

        adminTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);     // columns share the width evenly
        int[] widths = {90, 86, 60, 62, 50};
        for (int i = 0; i < widths.length; i++) {
            adminTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        adminTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                cell.putClientProperty("html.disable", Boolean.TRUE);       // names are shown as plain text
                cell.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
                cell.setHorizontalAlignment(column == 3 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                cell.setForeground("Locked".equals(value) ? DANGER : TEXT);
                return cell;
            }
        });

        adminScroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        adminScroll.getViewport().setBackground(Color.WHITE);
        adminScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        adminScroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        adminScroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
    }

    private void openHistory() {
        ArrayList<String> history = currentUser.getHistory();
        historyCountLabel.setText(history.size() + (history.size() == 1 ? " transaction" : " transactions"));

        showTransactions(historyList, history, Integer.MAX_VALUE);       // newest first
        showCard("history");
    }

    // ==================================================================
    // SMALL HELPERS
    // ==================================================================

    // Shows a message in a label: red for errors, green for success.
    private void setMessage(JLabel label, String text, boolean isError) {
        label.setText(text);
        label.setForeground(isError ? DANGER : SUCCESS);
    }

    // 1234.5 -> "GHS 1,234.50"
    private String money(double amount) {
        return String.format(Locale.US, "GHS %,.2f", amount);
    }

    // 0241111111 -> "024 111 1111"
    private String formatPhone(String phone) {
        if (phone.length() != 10) return phone;
        return phone.substring(0, 3) + " " + phone.substring(3, 6) + " " + phone.substring(6);
    }

    // ==================================================================
    // DRAWING HELPERS
    // ==================================================================

    // Draws one row of a transaction list. It reuses TransactionRow, which reads a saved
    // record such as "Sent GHS 120.0 to Kofi Boateng" and draws a coloured icon, the title
    // and the amount (green for money in, red for money out).
    private static class TransactionRenderer implements ListCellRenderer<String> {

        static final String EMPTY = "no-transactions";      // a marker value, not shown to the user

        @Override
        public Component getListCellRendererComponent(JList<? extends String> list, String value,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            if (EMPTY.equals(value)) {
                JLabel label = new JLabel("<html><div style='text-align:center'>No transactions yet<br>"
                        + "Make a deposit to get started</div></html>", SwingConstants.CENTER);
                label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
                label.setForeground(MUTED);
                label.setBorder(BorderFactory.createEmptyBorder(34, 10, 34, 10));
                return label;
            }
            boolean last = index == list.getModel().getSize() - 1;     // no divider under the last row
            return new TransactionRow(value, !last);
        }
    }

    // A thin, modern scrollbar with no arrow buttons.
    private static class SlimScrollBarUI extends BasicScrollBarUI {

        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xBCCCDC);
            trackColor = Color.WHITE;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) { return invisibleButton(); }

        @Override
        protected JButton createIncreaseButton(int orientation) { return invisibleButton(); }

        private JButton invisibleButton() {
            JButton button = new JButton();
            Dimension zero = new Dimension(0, 0);
            button.setPreferredSize(zero);
            button.setMinimumSize(zero);
            button.setMaximumSize(zero);
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            // draw nothing: the track is invisible
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(thumbBounds.x + 1, thumbBounds.y, thumbBounds.width - 2, thumbBounds.height, 8, 8);
            g2.dispose();
        }
    }
}
