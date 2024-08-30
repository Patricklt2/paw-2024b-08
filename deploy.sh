mvn clean package
scp ./webapp/target/paw-2024b-08.war "$1@pampero.itba.edu.ar:/tmp/paw-2024b-08.war"
ssh "$1@pampero.itba.edu.ar" "bash -e ~/.paw/deploy.sh"
