# How long did you spend on the coding challenge?

I spent approximately 15 hours on the coding challenge.

# What would you add to your solution if you had more time?

What would you add to your solution if you had more time? If you didn't spend much time on the coding test then use this as an opportunity to explain what you would add.
1. I would use the Pokémon Api to populate the database with more Pokémon data.
2. I wasn't able to implement Shell command level testing using spring-shell-test-autoconfigure.
3. I would introduce selling functionality for users to sell their owned Pokémon back to the market.
4. I would make it so a user could have more than one portfolio.
5. I would implement user authentication and authorization to secure user portfolios. 
6. I would introduce the concept of time so after the user has completed their actions the market would close and the 
   prices would update based on supply and demand.
7. I would introduce news events that would affect the market prices of certain Pokemon (Possibly using AI to 
   generate the events). 


What was the most useful feature that was added to the latest version of your chosen language? Please include a snippet of code that shows how you've used it.

Im using som moerdern Java features such as var for local variable type inference and text blocks for multi-line 
strings. I only use them where the variable is short lived and the type is obvious from the context.
```
var ex = assertThrows(PortfolioNotFoundException.class,
         () -> portfolioCommand.viewPortfolio());
```

I try to use Optional to avoid null checks and NullPointerExceptions. This tends to make the code more readable.

```
Optional.ofNullable(marketRepository.findByName(name))
.filter(list -> !list.isEmpty())
.map(list -> list.get(0))
.orElseThrow(() -> new java.util.NoSuchElementException("No market found with name: " + name));

```

How would you track down a performance issue in production? Have you ever had to do this?

Yes I have had to track down performance issues in production. 

1. I would start by gathering metrics and logs to identify where the bottleneck is occurring.
2. I would look at when the issue started and see if there were any recent changes or deployments that could have caused it.
3. If I think the issue is related to JAVA code I would use a profiler to analyze the application's performance and 
   identify any slow methods or memory leaks.
4. Check the network health and database performance to see if there are any issues there. Check the throughput and 
   latency of the network, database queries and S3.
5. Are pods being restarted or throttled in Kubernetes?

Please describe yourself using JSON.

```
{
  "name": "Anton Maeso",
  "role": "Software Developer",
  "skills": [
    "Java",
    "Spring Boot",
    "Kubernetes",
    "Docker",
    "AWS"
  ],
  "personality_traits": [
    "Curious",
    "Diligent",
    "Adaptable",
    "Collaborative"
  ],
  "interests": [
    "Hiking",
    "Racket Sports",
    "Bouldering",
    "Wine Making"
  ]
}

```
