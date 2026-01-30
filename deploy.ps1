param (
    [Parameter(Mandatory=$true)]
    [string]$User
)

mvn clean package
scp ./webapp/target/paw-2024b-08.war "$User@pampero.itba.edu.ar:/tmp/paw-2024b-08.war"
ssh "$User@pampero.itba.edu.ar" "bash -e ~/.paw/deploy.sh"