const URL_API_MOVEMENTS = 'http://localhost:8080/account-movements';
new Vue({
    el: '#app',
    data: {
        accountMovements: [],
    },
    computed: {

    },
    methods: {
        search() {
            console.log(`Buscando movimientos`);
            this.fetchData();
        },
        fetchData() {
            this.accountMovements = [];
            const $el = this;
            let source = new EventSource(URL_API_MOVEMENTS);
            source.addEventListener("message", function (e) {
                const movement = JSON.parse(e.data);
                console.log(movement);
                $el.accountMovements.push(movement);

            });
            source.addEventListener("error", function (e) {
                source.close();
            });
            source.addEventListener("onTerminate", function (e) {
                console.log('termino');
            });
        },
        deleteMovement(movementId) {
            const URL = `${URL_API_MOVEMENTS}/${movementId}`;
            fetch(URL, {
                method: 'DELETE',
            })
                .then(response => {
                    if (!response.ok) {
                        throw new Error('Error en la solicitud');
                    }
                    return response;
                })
                .then(data => {
                    console.log('Respuesta del servidor:', data);
                    this.fetchData();
                    alert('Movimiento eliminado ' + userId);
                })
                .catch(error => {
                    console.error('Error:', error);
                });
        }
    }
});