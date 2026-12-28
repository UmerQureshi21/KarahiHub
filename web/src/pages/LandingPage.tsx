import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import Hero from "../components/Hero";
import TopFoodCarousel from "../components/TopFoodCarousel";
import TopFoodDisplay from "../components/TopFoodDisplay";
import About from "../components/About";
import { TOP_RECIPES } from "../data/mockRecipes";

const CAROUSEL_HEIGHT = 500;

// Footer links sit on the dark --primary background, so hover lightens + underlines
const footerLinkClass =
  "text-gray-200 hover:text-white hover:underline transition-colors duration-200";

export default function LandingPage() {
  const [windowWidth, setWindowWidth] = useState<number>(window.innerWidth);
  useEffect(() => {
    const handleResize = () => setWindowWidth(window.innerWidth);
    window.addEventListener("resize", handleResize);
    return () => window.removeEventListener("resize", handleResize);
  }, []);

  return (
    <div id="top" className="bg-[#F5F0E9]">
      <Hero />
      <About />
      {/* id is the target of the hero's "View the Top Recipes" button and the footer link */}
      <h2
        id="top-recipes"
        className="fred-bold text-[40px] md:text-[56px] lg:text-[80px] text-center text-[var(--primary)] mb-[50px] md:mb-[100px] px-[20px] scroll-mt-[20px]"
      >
        View the <span className="text-[var(--secondary)]">Top</span> Recipes
      </h2>
      {/* Auto-scrolling carousel on wide screens, swipe-style display on small ones */}
      {windowWidth >= 800 ? (
        <TopFoodCarousel
          recipes={TOP_RECIPES}
          flowSpeed={60}
          carouselHeight={CAROUSEL_HEIGHT}
          width={`${CAROUSEL_HEIGHT - 50}px`}
          height={CAROUSEL_HEIGHT - 50}
        />
      ) : (
        <TopFoodDisplay recipes={TOP_RECIPES} />
      )}

      {/* Closing call to action: one honest ask, no made-up numbers or testimonials */}
      <section className="w-full px-[20px] md:px-[60px] lg:px-[120px] py-[96px] md:py-[128px] mt-[40px] md:mt-[60px]">
        <div className="max-w-[1200px] mx-auto flex flex-col lg:flex-row lg:items-end lg:justify-between gap-[40px]">
          <div className="max-w-[720px]">
            <h2 className="fred-bold text-[36px] md:text-[48px] lg:text-[64px] leading-[1.1] text-[var(--primary)]">
              Somebody in your family makes it best.
            </h2>
            <p className="fred-light text-[18px] md:text-[20px] leading-[1.6] text-[#4b4b47] mt-[24px] max-w-[46ch]">
              Write it down before it only lives in someone&apos;s memory. Add
              the quantities, the steps and a photo, and it&apos;s here for
              whoever cooks it next.
            </p>
          </div>
          <div className="flex flex-col sm:flex-row lg:flex-col items-start gap-[16px] shrink-0">
            <Link
              to="/auth"
              className="bg-[var(--secondary)] text-white px-[32px] py-[16px] rounded-[12px] fred-bold text-[18px] hover:bg-[var(--primary)] transition-colors duration-150 focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[var(--secondary)]"
            >
              Share a family recipe
            </Link>
            <a
              href="#top-recipes"
              className="fred-med text-[16px] text-[var(--secondary)] underline underline-offset-4 decoration-[var(--secondary)]/40 hover:decoration-[var(--secondary)] transition-colors duration-150 py-[8px]"
            >
              or look at the top recipes first
            </a>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="bg-[var(--primary)] text-[var(--surface)] py-[40px] px-[20px] md:px-[60px]">
        <div className="max-w-[1200px] mx-auto">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-[30px] md:gap-[40px]">
            <div>
              <div className="flex items-center gap-[8px] mb-[15px]">
                <img
                  src="/logo.png"
                  alt="Karahi Hub Logo"
                  className="w-[40px]"
                />
                <h3 className="fred-bold text-[24px]">Karahi Hub</h3>
              </div>
              <p className="fred-light text-[14px] text-gray-200">
                Preserving Pakistani flavors, one recipe at a time.
              </p>
            </div>

            {/* In-page anchors scroll to sections; the rest are real routes */}
            <div>
              <h4 className="fred-bold text-[18px] mb-[15px]">Quick Links</h4>
              <ul className="space-y-[10px] fred-light text-[14px]">
                <li>
                  <a href="#top" className={footerLinkClass}>
                    Home
                  </a>
                </li>
                <li>
                  <a href="#about" className={footerLinkClass}>
                    About Us
                  </a>
                </li>
                <li>
                  <a href="#top-recipes" className={footerLinkClass}>
                    Top Recipes
                  </a>
                </li>
                <li>
                  <Link to="/auth" className={footerLinkClass}>
                    Sign Up / Sign In
                  </Link>
                </li>
              </ul>
            </div>

            <div>
              <h4 className="fred-bold text-[18px] mb-[15px]">
                Connect With Us
              </h4>
              <p className="fred-light text-[14px] text-gray-200 mb-[15px]">
                Got a dish your family is known for? Put it on Karahi Hub.
              </p>
              <Link to="/auth" className={footerLinkClass}>
                Create a free account →
              </Link>
            </div>
          </div>

          <div className="border-t border-[var(--surface)]/20 mt-[30px] pt-[20px] text-center">
            <p className="fred-light text-[14px] text-gray-200">
              © {new Date().getFullYear()} Karahi Hub. All rights reserved.
            </p>
          </div>
        </div>
      </footer>
    </div>
  );
}
