import React from 'react'
import { Outlet } from 'react-router'
import Navbar from "../components/Navbar.tsx"
function RootLayout() {
  return (
    <div className="w-full">
      <Navbar />
      <Outlet />
    </div>
  )
}

export default RootLayout
