import React from 'react'
import { Button } from './ui/button'
import { NavLink } from "react-router";

function Navbar() {
  return (
    <nav className="w-full border-b border-gray-600 md:h-14 py-5 md:py-0 gap-4 md:gap-4 flex md:flex-row gap-4 md:gap-0 md:h-14 rounded-md justify-between items-center px-6">
      {/* brand */}
      <div className='font-semibold items-center flex gap-2'>
        <span className="inline-block text-center h-6 w-6 rounded-md bg-gradient-to-r from-primary to-primary/40">{"S"}</span>
        <span className='text-base tracking-tight'>AuthApp</span>
      </div>
      {/* links */}
      <div className="flex gap-4 items-center">
       <NavLink to={"/home"}>Home</NavLink>
        <NavLink to ={"/login"}>
            <Button size={"sm"} className='cursor-pointer' variant={"outline"}>Login</Button>
        </NavLink>



       <NavLink to={"/signup"}>
         <Button size={"sm"} className='cursor-pointer ' variant={"outline"}>Signup</Button>
       </NavLink>
      </div>
    </nav>    

  )
}

export default Navbar
