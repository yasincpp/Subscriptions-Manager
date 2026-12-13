# Subscriptions Manager

A Java-based terminal application for managing user profiles, subscriptions, and recurring payments. The application allows users to track their subscriptions, record payments, monitor renewal dates, and manage subscription lifecycles.

The project uses the DAO design pattern.

## How to compile & run
- Have Maven installed
- To compile run: mvn clean compile
- To run: mvn exec:java -Dexec.mainClass="finance.Main"
- Initialize a MySQL database and execute the .sql file
- Update database\SingleConnection.java with your password

## 1. Main Features

- Create, select, view, and delete profiles.
- Add, view, update, and delete subscriptions.
- Record and manage subscription payments.
- Track subscription statuses and renewal dates.
- View payment history.
- Get subscriptions and payments within a date range.
- _Financial overview to be added later._

## 2. Models

The application is built around three main entities:

#### Profile

#### Subscription

#### Payment


### Entity Relationships

- One Profile can have multiple Subscriptions.
- One Subscription can have multiple Payments
- Each Subscription belongs to one Profile
- Each Payment belongs to one Subscription

### Lifecycle Rules

- A newly created subscription always starts with `PENDING` status
- Its next renewal date is initially `NULL`
- A successful payment (`PAID`) activates a `PENDING` subscription
- When activated, the payment date becomes the subscription's start date, and the next renewal date is calculated according to its billing cycle
- An active subscription becomes `EXPIRED` when its renewal date has passed without renewal
- A successful payment can reactivate an expired subscription, starting a new billing period from the payment date
- A successful renewal payment on an active subscription advances its existing renewal date by one billing cycle
- A canceled subscription cannot be reactivated through payment processing
- The subscription remains active on its renewal date and expires only after that date has passed

## 3. Payment Rules

Payments are linked to subscriptions.

- The payment amount is inherited from the associated subscription's price
- Only payments with `PENDING` status can be updated
- `PAID` and `FAILED` payments cannot be modified
- A pending payment can transition to `PAID` or `FAILED`
- A successful payment triggers the appropriate subscription lifecycle operation
- Canceled subscriptions cannot be selected when creating new payments, only the payment's current subscription can be displayed as a special edge case (even if it is canceled)

## 4. Data Integrity

- Subscription operations verify that the subscription belongs to the selected profile.
- Payments reference their associated subscriptions through foreign keys.
- Deleting a profile cascades to its subscriptions.
- Deleting a subscription cascades to its associated payments.
- Subscription renewal dates are nullable because newly created subscriptions are not active by default.


## 5. Technologies used

- Maven
- MySQL
- JDBC
- MySQL Connector/J
