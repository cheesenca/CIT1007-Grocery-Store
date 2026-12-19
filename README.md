# Grocery Store
This application can store customer personal data, stock data, and also data on goods that have been purchased. These things can make it easier for the admin in a grocery store company to store and manage fairly large data.

## Background
This application was created to help the grocery store admin to manage customer data, available items, and also purchases that have taken place. With this application, data will be managed automatically and stored in the database, so it is
not easy to lose. In addition, this application can make it easier for admin or boss in writing data. Finally, this application can also store data, buyer data, and the last transaction they made.

## Authors
| Student ID   | Name                        | 
|--------------|-----------------------------|
| 001202300054 | Kevin Juan Carlos           |
| 001202300076 | Wilibold Gualbertus Affrial |
| 001202300044 | Zephylarius Sitanggang      |

## Prerequisites
- Java Development Kit (8 or newer) 
- MySQL (5.7+/8.x) or MariaDB (10.x)
- XAMPP

## Folder Structure
```
GroceryStore/
│ 
├── .vscode/
│   ├── launch.json                  
│   └── settings.json   
│             
├── bin/
│                             
├── lib/
│   └── mysql-connector-java-8.0.23.jar 
│  
├── sql/
│   └── grocery_store.sql            
│                                    
├── src/com/grocery/app/
│   ├── Main.java           
│   │         
│   ├── model/                       
│   │   ├── BaseEntity.java          
│   │   ├── Customer.java            
│   │   ├── Item.java                
│   │   ├── Order.java               
│   │   ├── OrderDetail.java                            
│   │   ├── OrderSummary.java        
│   │   └── Payment.java
│   │                                          
│   ├── db/                          
│   │   └── DBConnection.java
│   │        
│   ├── dbAccess/                    
│   │   ├── CustomerDBAccess.java   
│   │   ├── ItemDBAccess.java       
│   │   ├── OrderDBAccess.java                   
│   │   ├── OrderDetailDBAccess.java 
│   │   └── PaymentDBAccess.java     
│   │
│   ├── controller/                 
│   │   ├── CustomerController.java  
│   │   ├── ItemController.java      
│   │   ├── OrderController.java     
│   │   ├── PaymentController.java   
│   │   └── impl/                    
│   │       ├── CustomerImpl.java    
│   │       ├── ItemImpl.java        
│   │       ├── OrderImpl.java                         
│   │       └── PaymentImpl.java                                     
│   │
│   └── view/                        
│       ├── Homepage.java            
│       ├── ManageCustomerForm.java  
│       ├── ManageItemForm.java      
│       ├── PlaceOrderForm.java      
│       ├── ViewOrderForm.java       
│       ├── PaymentForm.java         
│       ├── ViewPaymentForm.java     
│       └── FormUtil.java                                              
│
├── .gitignore  
│           
├── config.properties                    
│
└── README.md                        
```