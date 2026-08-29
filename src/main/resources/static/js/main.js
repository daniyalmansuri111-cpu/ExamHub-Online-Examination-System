document.addEventListener("DOMContentLoaded", () => {

    // Navbar shadow on scroll
    const navbar = document.querySelector(".examhub-navbar");

    window.addEventListener("scroll", () => {

        if (window.scrollY > 20) {
            navbar.style.boxShadow =
                "0 8px 25px rgba(15, 23, 42, 0.08)";
        } else {
            navbar.style.boxShadow = "none";
        }

    });


    // Animate elements when they enter viewport
    const cards = document.querySelectorAll(
        ".feature-card, .step-card"
    );

    const observer = new IntersectionObserver(
        (entries) => {

            entries.forEach((entry) => {

                if (entry.isIntersecting) {

                    entry.target.style.opacity = "1";
                    entry.target.style.transform = "translateY(0)";

                }

            });

        },
        {
            threshold: 0.15
        }
    );


    cards.forEach((card) => {

        card.style.opacity = "0";
        card.style.transform = "translateY(25px)";
        card.style.transition =
            "opacity 0.6s ease, transform 0.6s ease";

        observer.observe(card);

    });

});