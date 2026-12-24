# Job Alerts

A Java tool that checks trading firms' job boards every day and sends a Mac notification when a new internship is posted.

I built it because checking career pages by hand takes a lot of time as a student, and I didn't want to miss an internship I'd be a good fit for.
## What it does
Checks several companies in one run (currently DRW, Five Rings, PDT Partners, and Jane Street). It finds internships by job title and employment type. It remembers past jobs, so it only alerts you to new ones. Skips a company if the job board cannot be found. Runs everyday at 9:00 AM using macOS 'Launchd'

- Checks several companies in one run (currently DRW, Five Rings, PDT Partners and Jane Street)
- Finds internships by job title and by Employment Type
- Remembers past jobs, so it only alerts on new ones
- Skips a company if its job board can't be found, and carries on with the rest
- Runs every day at 9:00 AM using macOS `launchd`

## Example output

```
drweng: 138 jobs
fiveringsllc: 22 jobs
pdtpartners: 16 jobs
Summer 2027 Software Engineering Intern
New York, NY
https://job-boards.greenhouse.io/pdtpartners/jobs/8077685

janestreet: 215 jobs
```

## How it works

Every morning at 9, my Mac runs Job Alerts on its own. It starts by loading the IDs of every job it has already shown me, then goes through four companies one at a time, asking Greenhouse, the site that hosts their job boards, for their current openings. For each job, it checks two things: is it an internship, and is it new to me? If both are true, it logs the job and remembers its ID so I never get alerted about it twice. Once it's been through all four companies, it saves the updated list and sends me one notification with the number of new internships. If there's nothing new, it stays quiet.

## Project structure
First, I list the four companies I'm tracking: DRW, Five Rings, PDT Partners and Jane Street, using the names Greenhouse has for them in its web addresses. Then I create one HTTP client, which is what sends requests to the internet, and reuse it for all four. Next, I load the job IDs I've already seen from a text file into a HashSet, so I can check whether a job is new. The first time the program runs, that file doesn't exist yet, so I check for it first to avoid a crash. Last, I start a counter at zero to track how many new internships I find. All of this sits above the loop because it only needs to happen once.

Next, the program goes through the companies one at a time. For each one, it puts the company's name into a Greenhouse web address, so the same code works for all four. It sends a request asking for that company's jobs and waits for the answer, which comes back as plain text. Before using it, I check the status code: 200 means it worked. If I get anything else, like a 404 because a company's name is wrong, the program prints a message and moves on to the next company, so one bad response doesn't stop the whole run.

The answer from Greenhouse is one long JSON string, so I use a library called Gson to turn it into Java objects. Then I go through each job, print the title, location, and link, save the ID, and increment my counter.

Once I'm done with all the companies, I save every ID I've seen back to the text file for tomorrow. If I find anything new, my program uses a built-in Mac tool to pop up a notification with the count.
## Run it

Needs macOS and Java 17 or newer. Gson is included in `lib`.

```
git clone https://github.com/tenuuno1806-ux/job-alerts.git
cd job-alerts
sh run.sh
```

To see every internship again, delete `seen.txt`.

### Add a company

Add its Greenhouse name to the `companies` list in `App.java`. It's the last part of the company's job board link: `job-boards.greenhouse.io/<name>`.

### Run it every day

Change the paths in `com.tenuuno.jobalerts.plist` to match your computer, then run:

```
cp com.tenuuno.jobalerts.plist ~/Library/LaunchAgents/
launchctl bootstrap gui/$(id -u) ~/Library/LaunchAgents/com.tenuuno.jobalerts.plist
```

## A bug worth mentioning

Jane Street showed 215 jobs but 0 internships, with no error. I searched the raw JSON and found that they label internships in an Employment Type field, while the title only says something like "Cybersecurity Engineer". Checking that field as well fixed it, and it also found a DRW listing that the title check would have missed.

## Limitations and next steps

- Only works with companies that use Greenhouse
- The title check can also match words like "internal" or "international"
- If the internet is down, the run stops and tries again the next day
- Next: send alerts to my phone, and add companies that use other job boards

## What I learned

**Working with a REST API.** I had never called an API from Java before. I learned to send a request with `HttpClient`, check the status code before trusting the response, and use Gson to turn JSON into objects. What made it click was seeing that each `{ }` in the JSON maps to its own class, which is why a job's location needed a `Location` class instead of a `String`.

**No error doesn't mean it's correct.** Jane Street showed 215 jobs and 0 internships, and nothing crashed. That number looked wrong, so I checked the raw JSON and found they label internships in a separate Employment Type field. My filter only read titles, so it skipped about 40 internships. Now I check whether a result makes sense, not just whether the code runs.

**Choosing a data structure for a reason.** The program has to ask, "Have I seen this job?" for every internship it finds. A `HashSet` answers that in O(1) on average, while a list would have to be searched each time. I also learned that a variable disappears when the program ends, so I save the IDs to a file and load them on the next run.

**Isolating a problem.** When notifications didn't appear, I ran the notification command by itself in the terminal. It didn't show up there either, which told me the problem was my Mac's settings and not my Java code.

**Running code without an IDE.** Clicking Run in VS Code hides a lot. To schedule the program, I had to compile and run it from a shell script and set up a `launchd` job to start it every day.
