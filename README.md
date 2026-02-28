This Expense Tracker app is built completely in pure Java using the Java Swing framework for the graphical user interface. It follows a clean architecture that separates the User Interface (what you see) from the Business Logic (how the app processes numbers) and the Data Storage (how the app saves files).

Here is a breakdown of every single file in the project, what it does, and how all the features work together:

🚀 1. The Entry Point

Main.java
What it does: This is the starting point of the entire application.
How it works: It contains the public static void main(String[] args) method. It uses SwingUtilities.invokeLater() to safely launch the GUI on the Event Dispatch Thread (which is the standard, thread-safe way to start any Swing app). It simply creates the 

MainFrame
 window and makes it visible.
🏠 2. The Main Window Architecture

MainFrame.java
What it does: This is the main window (JFrame) that holds everything else.
How it works:
It sets up the window size (900x600) and title.
It creates a Top Panel that permanently displays the "Total Spent" label.
It creates a Left Navigation Panel with 5 buttons ("Add Expense", "View All", etc.).
It creates a Center Content Area using a CardLayout. A CardLayout is like a deck of cards — it holds all 5 of our different feature screens, but only shows one at a time on top. When you click a navigation button on the left, 

MainFrame
 tells the CardLayout to flip to the correct screen.
🧠 3. The Core Logic & Data

Expense.java
 (The Model)

What it does: This is a simple blueprint (a POJO - Plain Old Java Object) that represents a single expense.
How it works: It holds variables for the id, name, amount, category, 

date
, and note. It provides standard 

get
 and 

set
 methods so other files can read and write this data.

ExpenseManager.java
 (The Brains / Controller)

What it does: This handles all the actual business logic of the app. It manages the list of expenses in memory while the app is running.
How it works: It contains methods like 

addExpense()
, 

deleteExpense()
, 

updateExpense()
, 

filterByCategory()
, and 

getTotalSpent()
. Whenever an expense is added, deleted, or updated, this class immediately tells the 

FileHandler
 to save the new data to the hard drive so nothing is lost.

FileHandler.java
 (The Database / Storage)

What it does: It handles reading from and writing to the expenses.csv file on your computer.
How it works:
When the app starts, 

loadExpenses()
 reads the CSV file line-by-line, parses the text back into dates and numbers, creates 

Expense
 objects, and returns them to the 

ExpenseManager
.
Whenever changes happen, 

saveExpenses()
 converts the list of 

Expense
 objects back into comma-separated text strings and overwrites the CSV file.
🧩 4. The 5 Feature Screens (The Cards)
These are the five visual panels that swap in and out of the center of 

MainFrame
 when you click the side buttons:


AddExpensePanel.java
 (Adding & Editing)

What it does: Provides the form where users type in a new expense.
Features: It contains text fields for the Name and Amount, a dropdown for Category, a clickable Spinner for the Date, and a text box for Notes.
Validation: If you hit "Add Expense", it checks if the amount is a valid positive number. If you type letters into the amount field, it blocks the save and shows a red error label instead of crashing.
Note: This panel does double-duty! If you click "Edit" on the View screen, it loads the existing expense data into these fields and changes the button to say "Update Expense".

ViewExpensesPanel.java
 (The Main List)

What it does: Shows every single expense in a large, scrollable table.
Features: Uses a JTable with alternating colored rows for easy reading.
Interactions: You can click a row to select it. Once selected, clicking the "Edit Selected" button sends the data over to the 

AddExpensePanel
. Clicking the "Delete Selected" button permanently removes it from the list and tells the 

ExpenseManager
 to save the updated list to the CSV file. It correctly refreshes itself every time you click back to this tab.

FilterPanel.java
 (Category Filtering)

What it does: Lets you quickly see expenses for only one specific category.
Features: Has a dropdown at the top. When you select something like "Food" and hit Filter, it asks the 

ExpenseManager
 for a sub-list of only "Food" items, and updates the table below to show just those.

SummaryPanel.java
 (Monthly Totals)

What it does: Acts as a basic financial report to show how much you spent in a specific month.
Features: Has a Dropdown for the Month (Jan-Dec) and a Spinner for the Year (e.g., 2026). When you click "View Summary", it searches for all expenses that overlap with that exact month and year, displays them in a table, and calculates a special "Total Spent this Month" label at the bottom right.

SearchPanel.java
 (Keyword Search)

What it does: Allows you to find specific expenses if you have a long list.
Features: Has a text field where you can type any word. Hitting "Search" will scan both the Name and the Note of every expense. If the word matches, it displays those expenses in the table below. (e.g. typing "pizza" will find the expense named "pizza" or any expense where you wrote "pizza" in the notes).
Every single one of these 5 panels relies completely on the 

ExpenseManager
 to actually do the data work (adding, filtering, calculating), while the panels focus entirely on just displaying it cleanly to the user!
