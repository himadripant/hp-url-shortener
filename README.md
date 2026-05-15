# Introduction

URL Shortener supports shortening URLs with HTTP and HTTPS schemes. It can shorten upto 3,521,614,606,208 (3.5 trillion) shortened URLs with 7 digit shorted codes.

# Launching the application
## Prerequisite
JRE 21 should be installed in the machine.
Due to compatibility issues between Kotlin 2.2.x and JRE 25, using the JRE 21 (LTS) instead in the toolchain.
## Commandline
In the terminal, please use the following commands to clone the git repo and then to run
```shell
$ git clone git@github.com:himadripant/hp-url-shortener.git
Cloning into 'hp-url-shortener'...
...

$ pwd
/Users/../hp-url-shortener

$ ./gradlew bootRun

```

## Testing
- **Step 1.**, Use the following example payload on commandline 
```shell
curl -X POST --location 'http://localhost:8080/' \
--header 'Content-Type: application/json' \
--data '{
    "urlLong": "https://www.google.com",
    "userId": "validUserID"
}'
```
Full URL (`urlLong`) length is capped to **256 characters** and User Id (`userId`) to **64 characters**. 

This should return a JSON response similar to  
```shell
{
    "shortCode": "DGAGSA3",
    "userId": "validUserID",
    "urlLong": "https://www.google.com"
}
```
- **Step 2.**, from the response body use the value of the `shortCode` i.e. `$.shortCode` to make a get request. E.g. the extracted `shortCode` in the above example is `DGAGSA3`, then construct a URL in the browser — `http://localhost:8080/DGAGSA3`. 
- **Step 3.**, it should redirect to the Long URL requested in **Step 1.** payload i.e. `$.urlLong`. 

## To run the test cases 
```shell
$ ./gradlew test
```

