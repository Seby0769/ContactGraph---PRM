const login = document.querySelector('#login');

login.addEventListener ('submit' , async function(event){
    event.preventDefault();

    const userField = document.querySelector('#user');
    const passwordField = document.querySelector('#password');
    
    const userInput = userField.value;
    const passwordInput = passwordField.value;

    try {
        const response = await fetch ('/api/login', {
            method: 'POST',
            headers: {'Content-Type' : 'application/json'},
            body: JSON.stringify({username: userInput, password: passwordInput})
        });

        if (response.ok){
            window.location.href = "filespg.html"
        }
        else 
            return alert("Invalid user or password!")
    } catch (error) {
        console.error("no gud");
    }
 
});

