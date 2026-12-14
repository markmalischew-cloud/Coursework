//
// ФАЙЛ overloaded.hpp
//
#pragma once

namespace game
{

// Собирает несколько лямбд в один объект: все их operator() становятся перегрузками.
// Нужен для std::visit: для каждого типа варианта своя лямбда
template <typename... Handlers>
struct Overloaded : Handlers...
{
    using Handlers::operator()...;
};

template <typename... Handlers>
Overloaded(Handlers...) -> Overloaded<Handlers...>;

} // namespace game
