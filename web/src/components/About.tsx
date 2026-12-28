import { Link } from "react-router-dom";

// What you can actually do on Karahi Hub. Rows, not cards: the statement on the left
// carries the section, and this list stays light so the two don't compete.
const THINGS_TO_DO = [
  {
    title: "Find dinner by what fits tonight",
    text: "Filter by cook time, servings, category and rating.",
    to: "/app/search",
    isNew: false,
  },
  {
    title: "Ask the Kitchen",
    text: "Describe what you're craving in plain words and get recipes from the site.",
    to: "/app/assistant",
    isNew: true,
  },
  {
    title: "Keep the ones that work",
    text: "Favourite recipes, and rate the ones you've cooked.",
    to: "/app/favourites",
    isNew: false,
  },
  {
    title: "Share your family's version",
    text: "Upload it with photos, exact quantities and every step.",
    to: "/app/upload",
    isNew: false,
  },
];

// Landing-page section under the hero. Shown straight away (no scroll-in animation),
// so nothing is blank for people who skim quickly.
export default function About() {
  return (
    <section
      id="about"
      className="w-full px-[20px] md:px-[60px] lg:px-[120px] py-[80px] md:py-[128px]"
    >
      <div className="max-w-[1200px] mx-auto grid grid-cols-1 lg:grid-cols-[1.15fr_1fr] gap-[48px] lg:gap-[96px] items-start">
        {/* The statement: one big idea, left-aligned */}
        <div>
          <p className="fred-bold text-[14px] tracking-[0.08em] uppercase text-[var(--secondary)] mb-[16px]">
            Why Karahi Hub
          </p>
          <h2 className="fred-bold text-[36px] md:text-[48px] lg:text-[56px] leading-[1.1] text-[var(--primary)]">
            Recipes from home kitchens, not food blogs.
          </h2>
          <p className="fred-light text-[18px] md:text-[20px] leading-[1.6] text-[#4b4b47] mt-[24px] max-w-[34ch]">
            Pakistani home cooks writing down the dishes they grew up with: real
            quantities, honest cooking times, and no life story before the
            ingredients.
          </p>
        </div>

        {/* What you can do here, each row a link into the app */}
        <ul className="border-t border-[#d9d2c5]">
          {THINGS_TO_DO.map((item) => (
            <li key={item.title} className="border-b border-[#d9d2c5]">
              <Link
                to={item.to}
                className="group flex items-start justify-between gap-[24px] py-[24px] rounded-[4px] focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[var(--secondary)]"
              >
                <span>
                  <span className="flex items-center gap-[8px]">
                    <span className="fred-bold text-[20px] md:text-[22px] text-[var(--primary)] group-hover:text-[var(--secondary)] transition-colors duration-150">
                      {item.title}
                    </span>
                    {item.isNew && (
                      <span className="fred-bold text-[11px] uppercase tracking-[0.06em] px-[8px] py-[2px] rounded-full bg-[var(--secondary)] text-white">
                        New
                      </span>
                    )}
                  </span>
                  <span className="block fred-light text-[16px] leading-[1.5] text-[#5f5f5a] mt-[4px]">
                    {item.text}
                  </span>
                </span>
                <span
                  aria-hidden="true"
                  className="fred-bold text-[20px] text-[var(--secondary)] mt-[2px] transition-transform duration-150 ease-out group-hover:translate-x-[4px]"
                >
                  →
                </span>
              </Link>
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}
