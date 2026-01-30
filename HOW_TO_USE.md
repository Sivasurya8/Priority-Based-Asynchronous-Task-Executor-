# How to Use Priority Task Executor

You have a powerful Task Executor that handles **High Priority** tasks first and limits the speed of execution (Rate Limiting).

## 1. How to Test (Right Now)
To see it working on your computer immediately:
1.  Open this folder (`c:\Users\sivas\Downloads\projects\sheduler`).
2.  Double-click the file named **`run_demo.bat`**.
3.  A black window will open. You will see "High Priority" tasks finishing before "Low Priority" ones.

---

## 2. How to Add to Your Android/Java App

If you want to use this in your own app (like an Android app), follow these 2 steps:

### Step A: Copy the Files
Copy the **`com`** folder from:
`src/main/java/com`
...and paste it into your app's source code folder (usually `app/src/main/java/`).

Your structure should look like this:
```text
app/
  src/
    main/
      java/
        com/
          scheduler/          <-- The folder you pointed just now
            Priority.java
            Task.java
            RateLimiter.java
            PriorityTaskExecutor.java
```

### Step B: Write Code
Now, in your code (for example, in `MainActivity.java`), use it like this:

```java
import com.scheduler.*;

public class MyActivity {

    // 1. Create the Executor (Keep this alive, don't create it every time)
    // Settings: 4 threads, Max 8 threads, 50 tasks per second limit.
    PriorityTaskExecutor executor = new PriorityTaskExecutor(4, 8, 50);

    void onUserClickedPay() {
        // 2. Submit a HIGH priority task
        executor.submit(new Task("Payment", Priority.HIGH) {
            @Override
            public void run() {
                // Code to talk to bank API
                System.out.println("Processing Payment...");
            }
        });
    }

    void onSendAnalytics() {
        // 3. Submit a LOW priority task
        executor.submit(new Task("Analytics", Priority.LOW) {
            @Override
            public void run() {
                // Code to send usage data
                System.out.println("Sending stats...");
            }
        });
    }
}
```

## Summary
- **High Priority** = Runs ASAP.
- **Low Priority** = Runs when possible.
- **Rate Limit** = Prevents crashing your server/API by going too fast.
