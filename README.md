# Job Alerts

A Java tool that checks trading firms' job boards every day and sends a Mac notification when a new internship is posted.

I built it because checking career pages by hand takes a lot of time as a student, and I didn't want to miss an internship I'd be a good fit for.
## Features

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

1. Loads the IDs of jobs it has already seen from `seen.txt` into a `HashSet`
2. Requests each company's jobs from the public Greenhouse API with `HttpClient`
3. Turns the JSON response into Java objects with Gson
4. Keeps the internships that aren't in the set, prints them and saves their IDs
5. Sends one notification with the number of new internships

## Project structure

| File | What it does |
|---|---|
| `App.java` | Runs the whole process |
| `Job.java` | One job posting, and the check for whether it's an internship |
| `JobList.java` | The full list of jobs in a response |
| `Location.java` | A job's location |
| `Metadata.java` | Extra labels on a job, such as Employment Type |
| `run.sh` | Compiles and runs the program |
| `com.tenuuno.jobalerts.plist` | The daily schedule |

## Run it

Needs macOS and Java 17 or newer. Gson is included in `lib`.

```
git clone <your repo link>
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

## What I learned

## What I learned

**Working with a REST API.** I had never called an API from Java before. I learned to send a request with `HttpClient`, check the status code before trusting the response, and use Gson to turn JSON into objects. What made it click was seeing that each `{ }` in the JSON maps to its own class, which is why a job's location needed a `Location` class instead of a `String`.

**No error doesn't mean it's correct.** Jane Street showed 215 jobs and 0 internships, and nothing crashed. That number looked very wrong, so I searched the raw JSON and found that they label internships in a separate Employment Type field. My filter only read titles, so it had been skipping about 40 internships. Now I check whether a result makes sense, not just whether the code runs.

**Choosing a data structure for a reason.** The program has to ask "have I seen this job?" for every internship it finds. A `HashSet` answers that in O(1) on average, while a list would have to be searched each time. I also learned that a variable disappears when the program ends, so I save the IDs to a file and load them on the next run.

**Isolating a problem.** When notifications didn't appear, I ran the notification command by itself in the terminal. It didn't show up there either, which told me the problem was my Mac's settings and not my Java code.

**Running code without an IDE.** Clicking Run in VS Code hides a lot. To schedule the program, I had to compile and run it from a shell script and set up a `launchd` job to start it every day.