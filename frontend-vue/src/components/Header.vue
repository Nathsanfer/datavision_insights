<script setup>
import { ref } from 'vue'

const isMenuOpen = ref(false)

function closeMenu() {
    isMenuOpen.value = false
}
</script>

<template>
    <header class="sticky top-0 z-20 border-b border-[#e5e9e1]/80 bg-[#f7f8f3]/90 backdrop-blur-md">
        <div class="mx-auto flex min-h-20 max-w-350 items-center justify-between gap-4 px-5 py-3 sm:px-8 lg:px-12">
            <a href="#top" class="font-aclonica text-xl tracking-wide text-[#52761e] sm:text-2xl" @click="closeMenu">DataVision</a>

            <div class="hidden items-center gap-3 sm:flex">
                <RouterLink to="/login"
                    class="group flex items-center gap-2 rounded-xl bg-[#52761e] px-4 py-2.5 text-sm font-bold text-white shadow-lg shadow-[#52761e]/15 transition hover:bg-[#3f5e15]">
                    Acesse o sistema <span aria-hidden="true"
                        class="transition-transform group-hover:translate-x-0.5">↗</span></RouterLink>
                <RouterLink to="/register"
                    class="group flex items-center gap-2 rounded-xl border-2 border-[#52761e] bg-[#f7f8f3] px-4 py-2.5 text-sm font-bold text-[#52761e] shadow-lg shadow-[#52761e]/15 transition hover:bg-[#51761e30]">
                    Cadastre-se <span aria-hidden="true"
                        class="transition-transform group-hover:translate-x-0.5">↗</span></RouterLink>
            </div>

            <button
                type="button"
                class="grid h-10 w-10 place-items-center rounded-xl border border-[#d8e1d1] bg-white text-[#52761e] sm:hidden"
                :aria-expanded="isMenuOpen"
                aria-controls="home-mobile-menu"
                aria-label="Abrir menu"
                @click="isMenuOpen = !isMenuOpen"
            >
                <span class="flex w-5 flex-col gap-1.5">
                    <span class="h-0.5 w-full bg-current"></span>
                    <span class="h-0.5 w-full bg-current"></span>
                    <span class="h-0.5 w-3 bg-current"></span>
                </span>
            </button>
        </div>

        <nav v-if="isMenuOpen" id="home-mobile-menu" class="mx-auto grid max-w-350 gap-2 border-t border-[#e5e9e1] px-5 py-4 sm:hidden" aria-label="Menu principal">
            <RouterLink to="/login"
                class="flex items-center justify-center gap-2 rounded-xl bg-[#52761e] px-4 py-3 text-sm font-bold text-white shadow-sm transition hover:bg-[#3f5e15]"
                @click="closeMenu">
                Acesse o sistema <span aria-hidden="true">↗</span>
            </RouterLink>
            <RouterLink to="/register"
                class="flex items-center justify-center gap-2 rounded-xl border-2 border-[#52761e] bg-[#f7f8f3] px-4 py-3 text-sm font-bold text-[#52761e] transition hover:bg-[#51761e30]"
                @click="closeMenu">
                Cadastre-se <span aria-hidden="true">↗</span>
            </RouterLink>
        </nav>
    </header>
</template>