cd "$(dirname "$0")"
javac -cp "lib/*" -d out src/*.java && java -cp "out:lib/*" App